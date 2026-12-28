// 의사결정 기록의 정적 처리(경로 계산, 미반영 조회, ADR 형식 검사)를 담당한다. 의미 판단은 Skill이 한다.
// 직접 구현한 이유: 이 프로젝트의 기록 형식에 묶인 로직이고, ADR 도구를 쓰려면 Java 저장소에 npm 의존성을 추가해야 한다.
//
// Hook 용 (stdin으로 JSON을 받는다): session-start | pre-compact | gate
// 직접 실행용: status | adr-index | adr-check
import { execFileSync } from "node:child_process";
import { createHash } from "node:crypto";
import { existsSync, mkdirSync, readdirSync, readFileSync, writeFileSync } from "node:fs";
import { basename, dirname, join } from "node:path";
import { fileURLToPath } from "node:url";

const ADR_STATUSES = ["Proposed", "Accepted", "Rejected", "Deprecated", "Superseded"];
const ADR_SECTIONS = ["배경 및 문제", "검토한 대안", "결정", "결정 근거", "결과 및 Trade-off", "관련 항목"];
const INDEX_BLOCK = /<!-- adr-index -->[\s\S]*<!-- \/adr-index -->/;

const command = process.argv[2];
const isHook = ["session-start", "pre-compact", "gate"].includes(command);
const input = isHook ? JSON.parse(readFileSync(0, "utf8") || "{}") : {};
const cwd = input.cwd ?? process.cwd();

function git(args, dir = cwd) {
	try {
		return execFileSync("git", args, { cwd: dir, encoding: "utf8", stdio: ["ignore", "pipe", "ignore"] }).trim();
	} catch {
		return "";
	}
}

const read = (path) => readFileSync(path, "utf8").replaceAll("\r\n", "\n");
const commonDirOf = (dir) => git(["rev-parse", "--path-format=absolute", "--git-common-dir"], dir);

// 다른 저장소로 이동한 상태에서 실행되면 아무것도 하지 않는다.
const commonDir = commonDirOf(cwd);
if (!commonDir || commonDir !== commonDirOf(dirname(fileURLToPath(import.meta.url)))) {
	process.exit(0);
}

const worktree = git(["rev-parse", "--show-toplevel"]);
const adrDir = join(worktree, "docs", "adr");
// 워크트리를 지워도 기록이 남도록 메인 워크트리 한곳에 모은다.
const logDir = join(basename(commonDir) === ".git" ? dirname(commonDir) : worktree, ".decision-log");
const defaultBranch = git(["symbolic-ref", "--short", "refs/remotes/origin/HEAD"]).replace(/^origin\//, "") || "main";
const branch = git(["branch", "--show-current"]) || `detached-${git(["rev-parse", "--short", "HEAD"])}`;

// 브랜치마다 파일을 나눈다. 해시는 feat/a-b 와 feat-a/b 처럼 치환 후 같아지는 이름을 구분한다.
function logPath(name) {
	const issue = name.match(/(?:^|\/)(\d+)(?=[-_]|$)|(?:issue[-_]?|#)(\d+)/i);
	const prefix = issue ? `issue-${issue[1] ?? issue[2]}--` : "";
	const hash = createHash("sha1").update(name).digest("hex").slice(0, 6);
	return join(logDir, `${prefix}${name.replace(/[^\p{L}\p{N}._-]+/gu, "-")}-${hash}.md`);
}

function topics(path) {
	if (!existsSync(path)) {
		return [];
	}
	return read(path).split(/^## /m).slice(1).map((block) => ({
		title: block.split("\n", 1)[0].trim(),
		status: block.match(/^- 상태:[ \t]*(.*)$/m)?.[1].trim() || "상태 없음",
		target: block.match(/^- 반영:[ \t]*(.*)$/m)?.[1].trim() || "미분류",
	}));
}

const pending = (path) => topics(path).filter((topic) => topic.target === "미분류" || topic.target.endsWith("예정"));
const describe = (list) => list.map((topic) => `- ${topic.title} [${topic.status}, 반영: ${topic.target}]`).join("\n");

function ensureLogDir() {
	mkdirSync(logDir, { recursive: true });
	// 디렉터리가 스스로를 무시하게 해, .gitignore 가 다른 옛 브랜치에서도 추적되지 않게 한다.
	if (!existsSync(join(logDir, ".gitignore"))) {
		writeFileSync(join(logDir, ".gitignore"), "*\n");
	}
}

function status() {
	ensureLogDir();
	const current = logPath(branch);
	const lines = [`브랜치: ${branch}`, `기록 파일: ${current}${existsSync(current) ? "" : " (아직 없음)"}`];
	if (topics(current).length) {
		lines.push(describe(topics(current)));
	}
	const others = readdirSync(logDir)
		.filter((name) => name.endsWith(".md") && name !== basename(current) && pending(join(logDir, name)).length)
		.map((name) => `- ${name}: ${pending(join(logDir, name)).length}건`);
	if (others.length) {
		lines.push("미반영 주제가 있는 다른 브랜치의 기록:", ...others);
	}
	return lines.join("\n");
}

function sessionStart() {
	ensureLogDir();
	const lines = [];
	if (topics(logPath(branch)).length) {
		lines.push(`현재 브랜치(${branch})의 의사결정 기록: ${logPath(branch)}`, describe(topics(logPath(branch))));
	}
	if (branch !== defaultBranch && pending(logPath(defaultBranch)).length) {
		lines.push(`${defaultBranch} 기록에 미반영 주제가 있다: ${logPath(defaultBranch)}`);
	}
	if (input.source === "compact") {
		lines.push("컨텍스트가 압축되었다. 요약에 '기록되지 않은 설계 논의'가 있으면 decision-log Skill의 기록 대상이다.");
	}
	return lines.join("\n");
}

function adrs() {
	if (!existsSync(adrDir)) {
		return [];
	}
	return readdirSync(adrDir).filter((name) => name.endsWith(".md") && name !== "README.md").sort().map((name) => {
		const text = read(join(adrDir, name));
		return {
			name,
			text,
			title: text.match(/^# (.+)$/m)?.[1].trim() ?? "",
			date: text.match(/^- 작성일: (\d{4}-\d{2}-\d{2})$/m)?.[1] ?? "",
			status: text.match(/^- 상태: (\w+)/m)?.[1] ?? "",
		};
	});
}

function adrTable(list) {
	const rows = list.map((adr) => `| [${adr.name.slice(0, 4)}](${adr.name}) | ${adr.title.replace(/^ADR-\d+: /, "")} | ${adr.status} | ${adr.date} |`);
	return ["<!-- adr-index -->", "| 번호 | 제목 | 상태 | 작성일 |", "|---|---|---|---|", ...rows, "<!-- /adr-index -->"].join("\n");
}

const section = (text, name) => text.split(/^## /m).find((part) => part.split("\n", 1)[0].trim() === name)?.split("\n").slice(1).join("\n").trim() ?? "";

function adrErrors() {
	const list = adrs();
	const errors = [];
	const seen = new Map();
	for (const adr of list) {
		const fail = (message) => errors.push(`${adr.name}: ${message}`);
		const number = adr.name.match(/^(\d{4})-[a-z0-9-]+\.md$/)?.[1];
		if (!number) {
			fail("파일명은 NNNN-영문-소문자.md 형식이어야 한다");
			continue;
		}
		const topic = adr.title.replace(/^ADR-\d+: /, "");
		if (!adr.title.startsWith(`ADR-${number}: `)) {
			fail(`제목은 '# ADR-${number}: 제목' 형식이어야 한다`);
		}
		for (const key of [number, topic]) {
			if (seen.has(key)) {
				fail(`번호 또는 제목이 ${seen.get(key)} 와 중복된다`);
			}
			seen.set(key, adr.name);
		}
		if (!adr.date) {
			fail("'- 작성일: YYYY-MM-DD' 가 없다");
		}
		if (!ADR_STATUSES.includes(adr.status)) {
			fail(`상태는 ${ADR_STATUSES.join(", ")} 중 하나여야 한다`);
		}
		for (const name of ADR_SECTIONS.filter((item) => !section(adr.text, item))) {
			fail(`'## ${name}' 섹션이 없거나 비어 있다`);
		}
		if (adr.status === "Superseded") {
			const next = adr.text.match(/^- 상태: Superseded by .*\((\d{4}-[a-z0-9-]+\.md)\)/m)?.[1];
			const successor = list.find((item) => item.name === next);
			if (!successor) {
				fail("'- 상태: Superseded by [ADR-NNNN](파일명)' 으로 대체 ADR을 연결해야 한다");
			} else if (!successor.text.includes(`(${adr.name})`)) {
				fail(`대체 ADR ${next} 에 이 문서로 돌아오는 링크가 없다`);
			}
		}
		const ref = [defaultBranch, `origin/${defaultBranch}`].find((name) => git(["rev-parse", "--verify", "--quiet", name]));
		const merged = ref ? git(["show", `${ref}:docs/adr/${adr.name}`]).replaceAll("\r\n", "\n") : "";
		if (/^- 상태: Accepted/m.test(merged) && section(merged, "결정") !== section(adr.text, "결정")) {
			fail(`${defaultBranch}에 반영된 Accepted 결정을 덮어썼다. 새 ADR로 대체해야 한다`);
		}
	}
	const readme = join(adrDir, "README.md");
	if (list.length && (!existsSync(readme) || !read(readme).includes(adrTable(list)))) {
		errors.push("README.md: 목록이 최신이 아니다. `node .claude/hooks/decision-log.mjs adr-index` 를 실행한다");
	}
	return errors;
}

function adrIndex() {
	const readme = join(adrDir, "README.md");
	const text = read(readme);
	if (!INDEX_BLOCK.test(text)) {
		throw new Error("docs/adr/README.md 에 adr-index 표시가 없다");
	}
	writeFileSync(readme, text.replace(INDEX_BLOCK, () => adrTable(adrs())));
	return `ADR ${adrs().length}건을 목록에 반영했다`;
}

function gate() {
	const shell = input.tool_input?.command ?? "";
	const isPr = /create_pull_request$/.test(input.tool_name ?? "") || /(?:^|[\s;&|(])gh\s+pr\s+create(?=\s|$)/.test(shell);
	const isCommit = /(?:^|[\s;&|(])git(?:\s+-[cC]\s+\S+)*\s+commit(?=\s|$)/.test(shell);
	const problems = isPr || isCommit ? adrErrors() : [];
	if (isPr) {
		problems.push(...topics(logPath(branch)).filter((topic) => topic.target === "미분류")
			.map((topic) => `기록 '${topic.title}': 반영 위치가 미분류다 (${logPath(branch)})`));
	}
	if (!problems.length) {
		return "";
	}
	return JSON.stringify({
		hookSpecificOutput: {
			hookEventName: "PreToolUse",
			permissionDecision: "deny",
			permissionDecisionReason: `의사결정 기록 검사에서 다음 문제를 발견했다. 정리한 뒤 다시 실행한다.\n${problems.map((item) => `- ${item}`).join("\n")}`,
		},
	});
}

function adrCheck() {
	const errors = adrErrors();
	process.exitCode = errors.length ? 1 : 0;
	return errors.join("\n") || "ADR 형식에 문제가 없다";
}

const commands = {
	"session-start": sessionStart,
	// PreCompact 의 stdout 은 압축 요약 지시문으로 쓰인다.
	"pre-compact": () => "요약에 '기록되지 않은 설계 논의' 항목을 둔다. 의사결정 기록 파일에 아직 쓰지 않은 논의의 문제의식, 검토한 대안, 사용자가 확정한 결정과 근거, 미해결 사항을 보존하고, Claude의 제안과 사용자의 결정을 구분한다. 없으면 항목을 생략한다.",
	gate,
	status,
	"adr-index": adrIndex,
	"adr-check": adrCheck,
};
if (!commands[command]) {
	console.error(`사용법: decision-log.mjs <${Object.keys(commands).join("|")}>`);
	process.exit(1);
}
const output = commands[command]();
if (output) {
	console.log(output);
}

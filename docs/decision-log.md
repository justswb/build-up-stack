# 의사결정 기록 자동화

Claude Code와 평소처럼 대화하면 설계 고민과 결정이 임시 기록으로 쌓이고, PR을 만들거나 브랜치를 병합할 때 PR 본문과 ADR로 정리된다. 별도의 명령은 필요 없다.

## 구조

| 구성 요소 | 역할 |
|---|---|
| `CLAUDE.md` | 무엇을 언제 어디에 기록할지 정한 정책 |
| `.claude/skills/decision-log` | 대화에서 결정을 추출해 임시 기록을 쓰는 절차 |
| `.claude/skills/decision-pr` | 기록을 실제 변경과 대조해 PR 본문·ADR로 정리하는 절차 |
| `.claude/settings.json` | Hook 등록, 기록 파일 편집과 스크립트 실행 허용 |
| `.claude/hooks/decision-log.mjs` | 경로 계산, 미반영 조회, ADR 형식 검사 |
| `.github/pull_request_template.md` | PR 본문 구조 |
| `docs/adr/` | 장기 보존할 결정 |

의미 판단은 사용 중인 Claude Code 세션이 하고, 스크립트는 LLM이나 네트워크를 쓰지 않는다. API Key도 필요 없다.

## 실행 시점

| 시점 | 동작 |
|---|---|
| 응답을 마치기 전 | 기록할 논의가 있으면 Claude가 임시 기록을 쓰거나 갱신한다 |
| 세션 시작·재개·`/clear`·압축 직후 (`SessionStart`) | 현재 브랜치의 기록 경로와 주제 목록을 컨텍스트에 넣는다. 기록이 없으면 아무것도 넣지 않는다 |
| 압축 직전 (`PreCompact`) | 아직 기록하지 않은 논의를 요약에 남기라는 지시를 추가한다 |
| `git commit` 직전 (`PreToolUse`) | ADR의 형식, 중복, 목록, 확정된 결정의 덮어쓰기를 검사한다. 문제가 있으면 막는다 |
| PR 생성 직전 (`PreToolUse`) | 위 검사와 함께 `반영: 미분류`인 주제가 있으면 막는다 |

`Stop` Hook은 쓰지 않는다. 응답마다 Claude를 다시 실행시켜 토큰을 쓰고, 반복 실행될 위험이 있기 때문이다.

## 임시 기록

- 위치는 메인 워크트리의 `.decision-log/`이다. 연결된 워크트리도 같은 곳을 쓰므로 워크트리를 지워도 남는다.
- 브랜치마다 파일이 하나다. 브랜치 이름에 Issue 번호가 있으면(`feat/12-login`) 파일명이 `issue-12--`로 시작한다.
- 디렉터리 안의 `.gitignore`가 전체를 Git에서 제외한다.
- 자동으로 지우지 않는다. 모든 주제의 `반영`이 `PR #12`, `ADR-0001`, `Commit <해시>`, `제외`로 바뀌었으면 직접 지워도 된다.
- `git clean -fdx`는 이 기록도 지운다. `-e .decision-log`를 붙이면 남는다.

## 직접 확인하기

```bash
node .claude/hooks/decision-log.mjs status      # 현재 브랜치 기록과 미반영 주제
node .claude/hooks/decision-log.mjs adr-check   # ADR 검사
node .claude/hooks/decision-log.mjs adr-index   # ADR 목록 갱신
```

기록이 빠졌으면 "방금 논의를 기록해줘"라고 요청한다. Hook 등록 상태는 Claude Code의 `/hooks`에서 본다.

## 유지보수

| 바꿀 내용 | 고칠 곳 |
|---|---|
| 기록 대상과 제외 대상 | `CLAUDE.md`, `decision-log` Skill의 `description` |
| 임시 기록 항목 | `decision-log/SKILL.md`. `상태`와 `반영`은 스크립트도 읽는다 |
| ADR 항목과 상태 | `decision-pr/adr.md`와 스크립트의 `ADR_SECTIONS`, `ADR_STATUSES` |
| PR 본문 구조 | `.github/pull_request_template.md` |

끄려면 `.claude/settings.json`의 `hooks`와 `CLAUDE.md`의 정책을 제거한다.

## 한계

- 기록 여부는 Claude가 판단하므로 누락을 완전히 막을 수 없다. PR 준비 때 현재 대화를 다시 검토해 보완하지만, 이미 끝난 다른 세션에서 빠진 논의는 찾지 못한다.
- `Esc`로 중단한 응답은 기록 전에 끝날 수 있다.
- 압축 전에 Hook이 Claude에게 파일을 쓰게 할 수는 없다. 요약에 남기도록 지시해 보완한다.
- 검사는 Claude가 실행하는 명령에만 적용된다. 터미널이나 GitHub 웹에서 직접 한 커밋과 PR은 검사하지 않는다.
- 스크립트는 기록 내용이 사실인지, 민감 정보가 있는지 판단하지 못한다. PR과 ADR은 게시 전에 사람이 확인한다.
- 임시 기록은 이 컴퓨터에만 있다. 브랜치 이름을 바꾸면 새 파일을 쓰게 되며, 이전 파일은 `status`의 다른 브랜치 목록에 나온다.
- Node.js가 없으면 Hook은 오류만 남기고 작업을 막지 않는다.

# ADR 작성 규칙

1. `docs/adr/README.md`에서 같은 주제의 ADR을 먼저 찾는다. 있으면 새로 만들지 않고 갱신하거나 대체한다.
2. 파일명은 `docs/adr/NNNN-영문-제목.md`로 하고, 번호는 기존 최댓값 다음을 쓴다.
3. 작성 후 `node .claude/hooks/decision-log.mjs adr-index`로 목록을 갱신하고 `adr-check`로 검사한다. 목록 표는 직접 고치지 않는다.

```markdown
# ADR-0001: 제목

- 작성일: 2026-01-31
- 상태: Accepted

## 배경 및 문제

## 검토한 대안

## 결정

## 결정 근거

## 결과 및 Trade-off

## 관련 항목
```

- 모든 섹션을 채운다. 실제로 논의하지 않은 내용은 만들지 않고 "논의한 대안은 없다"처럼 사실대로 쓴다.
- `관련 항목`에는 요구사항, Issue, PR, ADR 링크를 쓴다. PR 번호를 아직 모르면 브랜치 이름을 쓴다.
- 상태는 `Proposed`, `Accepted`, `Rejected`, `Deprecated`, `Superseded`만 쓴다. 사용자가 확정하지 않은 결정은 `Proposed`로 둔다.
- 기본 브랜치에 반영된 `Accepted` ADR의 결정을 바꿀 때는 원문을 고치지 않고 새 ADR을 쓴다. 이전 ADR의 상태를 `Superseded by [ADR-0005](0005-new-title.md)`로 바꾸고, 새 ADR의 `관련 항목`에 이전 ADR을 링크한다.

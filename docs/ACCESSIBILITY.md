# Accessibility

`python -m noxora_builder check-contrast` writes `docs/CONTRAST_REPORT.md`
with WCAG 2.x ratios for syntax colors on the editor, selection, active-line and
search-match backgrounds, UI text, diagnostics and terminal colors. Targets are
4.5:1 for text and 3:1 for non-text indicators. Approved colors are never
changed automatically.

## Current findings (Noxora Dark)

All seven Crimson Ice colors meet 4.5:1 on the editor background
(comments: 4.74:1). Five checks fall short:

| Check | Ratio | Smallest fix that reaches the target |
|---|---|---|
| Comments on active line | 4.06 | comments `#808080` → `#888888` (4.53) |
| Comments on search match | 3.45 | comments → `#959595` (4.55) |
| Comments on selection | 2.63 | comments → `#ABABAB` (4.53) — would make comments as bright as punctuation |
| Keywords on selection | 3.63 | lighten the selection background, or accept (selection is transient) |
| Input placeholder | 2.71 | `foregroundDim` `#5C5C5C` → `#636363` (3.01) |

Proposal: adopt `#888888` for comments (active line is permanent, so it matters
most) and `#636363` for placeholders; accept the selection and search cases,
which are transient states. These are proposals only and need design approval.

Not yet done: review with color-vision-deficiency simulation, and review in a
real VS Code window. Automated ratios are not a full WCAG audit.

# Accessibility

`python -m noxora_builder check-contrast` writes `docs/CONTRAST_REPORT.md`
with WCAG 2.x ratios for syntax colors on the editor, selection, active-line and
search-match backgrounds, UI text, diagnostics and terminal colors. Targets are
4.5:1 for text and 3:1 for non-text indicators. Approved colors are never
changed automatically.

## Current findings (Noxora Dark)

All seven Crimson Ice colors meet 4.5:1 on the editor background
(comments: 5.28:1).

Applied corrections (approved):

| Change | Reason | Result |
|---|---|---|
| Comments `#808080` → `#888888` | comments on the active line were 4.06:1 | 4.53:1 |
| `foregroundDim` `#5C5C5C` → `#636363` | input placeholders were 2.71:1 | 3.01:1 |

Accepted below target (transient states, by decision):

| Check | Ratio |
|---|---|
| Comments on selection | 2.93 |
| Keywords on selection | 3.63 |
| Comments on search match | 3.84 |

Not yet done: review with color-vision-deficiency simulation, and review in a
real VS Code window. Automated ratios are not a full WCAG audit.

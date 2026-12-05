# Design system

Every color lives in exactly one file under `palettes/`. Generators never
hard-code colors; `palettes/palette.json` is a generated, validated combination.

| File | Contents |
|---|---|
| `background.json` | Black Edition backgrounds plus derived neutral surfaces, borders and text greys |
| `syntax.json` | Crimson Ice syntax palette |
| `accent.json` | Ice Blue accent and the dark text used on it |
| `semantic.json` | Soft Professional diagnostics and Git colors |
| `terminal.json` | Copper & Ice terminal palette |
| `highlights.json` | Ice Highlight selection and search colors |
| `folders.json` | Crimson Steel folder colors |
| `typography.json` | Recommended editor font settings (documentation only) |

## Crimson Ice (syntax)

| Category | Color | Also used for |
|---|---|---|
| Keywords `#F07178` | Crimson | storage modifiers, `this`/`self` (italic), HTML/CSS tags, interpolation punctuation, Markdown headings |
| Functions `#82CFFF` | Ice Blue | methods, macros, CSS properties, JSON/YAML keys, links |
| Strings `#C3E88D` | Lime Green | template literals, characters, CSS values, inline code |
| Numbers `#FFCB6B` | Soft Gold | booleans, null, constants, enum members, decorators/annotations (italic), HTML attributes, CSS selectors |
| Types `#89DDFF` | Ice Cyan | classes, interfaces, structs, enums, generics, namespaces, operators, escapes, regular expressions |
| Comments `#888888` | Neutral Gray | italic (was `#808080`; raised for contrast on the active line) |
| Variables `#E4E4E4` | Soft White | parameters (italic), properties, editor foreground |
| Punctuation `#B0B0B0` | — | brackets, separators (derived neutral) |

Semantic token rules mirror the TextMate rules so that a language server never
recolors a token differently from the TextMate fallback.

## Typography

Themes cannot set fonts. The recommended settings (also in `typography.json`):

```json
{
  "editor.fontFamily": "'JetBrains Mono', Menlo, Monaco, 'Courier New', monospace",
  "editor.fontSize": 14,
  "editor.fontWeight": "400",
  "editor.lineHeight": 24,
  "editor.letterSpacing": 0.3,
  "editor.fontLigatures": true
}
```

Install JetBrains Mono from <https://www.jetbrains.com/lp/mono/> (or
`brew install --cask font-jetbrains-mono`).

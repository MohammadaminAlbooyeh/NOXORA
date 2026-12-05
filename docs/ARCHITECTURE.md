# Architecture

Noxora ships as a purely declarative VS Code extension: two JSON color themes,
one JSON file icon theme and SVG assets. There is no `main` entry point, no
activation event, no runtime dependency and no network access.

Everything else in the repository is a development-time build engine
(`src/noxora_builder`, Python 3.12+) that generates and validates those files.

```
palettes/*.json ──► generators/color_theme ──► themes/noxora-{dark,light}-color-theme.json
                    (workbench, textmate, semantic, terminal)

templates/*.svg ┐
palettes/folders├──► generators/folder_icons ──► icons/folders/*.svg ─┐
mappings/custom ┘                                                     ├─► generators/icon_theme ──► icons/noxora-icon-theme.json
upstream/.../version.lock.json ──► importers/material ──► icons/material/*.svg
                                                     └──► mappings/material/*.json ─┘

validators/* ──► `validate`, `check-contrast`, `package` (inspects the .vsix)
```

## Modules

| Module | Responsibility |
|---|---|
| `config.py` | Repository paths; loads and validates the authoritative palettes |
| `generators/workbench_colors.py` | 472 workbench color ids from the palettes |
| `generators/textmate_tokens.py`, `semantic_tokens.py` | Crimson Ice syntax rules |
| `generators/terminal_colors.py` | Copper & Ice ANSI colors |
| `generators/color_theme.py` | Assembles Noxora Dark; derives Noxora Light |
| `generators/folder_icons.py` | Renders folder SVGs from `templates/` |
| `generators/icon_theme.py` | Merges Material file mappings, overrides and folders |
| `importers/material.py` | Verified, byte-for-byte import of a pinned Material release |
| `validators/*` | Palette, theme, SVG/mapping, checksum, license, contrast and VSIX checks |
| `cli.py` | `python -m noxora_builder <command>` |

## Decisions

- **Released artifact as the Material source.** The importer reads
  `dist/material-icons.json` from the published `.vsix` of the pinned release:
  that file *is* the upstream build tooling's effective output, so no mapping is
  reconstructed by hand. The artifact is verified by SHA-256 before use.
- **One importer module** instead of four: download, verify, copy and record are
  one short linear process; splitting it added indirection without benefit.
- **Generated files are committed.** CI regenerates them and fails on any diff,
  which proves the build is deterministic and the committed files are current.
- **Noxora Light** predates the specification. It is kept and derived
  automatically from the dark theme; it is not part of the approved design and
  has had no design review.

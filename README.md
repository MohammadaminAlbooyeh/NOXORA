# Noxora Theme

> Deep black. Crimson energy. Icy precision.

A premium deep black theme for Visual Studio Code featuring **Crimson Ice**
syntax highlighting, **Ice Blue** accents, and authentic **Classic Material** file
and folder icons.

The extension contains two independently selectable parts:

- **Noxora Dark** — color theme (Noxora's own design)
- **Noxora Icons** — file icon theme: the original Material Icon Theme file
  and folder icons, bundled locally

It is purely declarative: no code runs, nothing is downloaded, and Material Icon
Theme does not need to be installed.

## Design

| | |
|---|---|
| Backgrounds | Editor `#121212` · Sidebar `#101010` · Activity bar & terminal `#0D0D0D` · Title & status bar `#080B10` · Active tab `#161616` |
| Syntax (Crimson Ice) | Keywords `#F07178` · Functions `#82CFFF` · Strings `#C3E88D` · Numbers `#FFCB6B` · Types `#89DDFF` · Comments `#888888` · Variables `#E4E4E4` |
| Accent | Ice Blue `#9AD5F5` |
| Diagnostics & Git | Error `#E57373` · Warning `#EAC58A` · Info `#9AD5F5` · Success `#8FB996` · Modified `#E09B72` · Added `#B4C795` |
| Terminal | Copper & Ice ANSI palette |
| File & folder icons | Original Material Icon Theme, unmodified |

## Screenshots

**Noxora Dark** with Noxora Icons:

![Noxora Dark](https://raw.githubusercontent.com/MohammadaminAlbooyeh/NOXORA/main/assets/screenshots/noxora-dark.png)

**Noxora Icons** also work with light themes:

![Noxora Icons on a light theme](https://raw.githubusercontent.com/MohammadaminAlbooyeh/NOXORA/main/assets/screenshots/noxora-light.png)

## Installation

From the Marketplace (once published): search for **Noxora**.

From a package:

```sh
code --install-extension dist/noxora-0.1.5.vsix
```

Then run **Preferences: Color Theme → Noxora Dark** and
**Preferences: File Icon Theme → Noxora Icons**.

### Recommended font settings

Install [JetBrains Mono](https://www.jetbrains.com/lp/mono/), then add:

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

Noxora never changes your settings.

## Supported files

File icons cover every association of Material Icon Theme 5.41.0: 1,393 file
extensions, 2,158 file names and 200 language ids, from Python, Rust and Go to
Docker, Terraform, Kubernetes manifests, package managers, CI configs and
databases. Folder icons cover 4,694 folder names (544 specialized folder
icons with open variants) — see
[docs/ICON_THEME.md](docs/ICON_THEME.md).

## Development

```sh
make setup      # Python 3.12+ and Node.js required
make build      # generate + validate + contrast report
make test
make package    # dist/noxora-<version>.vsix
```

See [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md), [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)
and [CONTRIBUTING.md](CONTRIBUTING.md).

## Known limitations

- Fonts cannot be set by a theme; see the recommended settings above.
- File icons follow file names, extensions and language ids; VS Code cannot
  detect frameworks from file contents.
- A few highlight combinations fall below 4.5:1 contrast; see
  [docs/ACCESSIBILITY.md](docs/ACCESSIBILITY.md).
- **Noxora Light** is an automatically derived variant without design review.

## Credits and license

Noxora's color themes are released under the MIT License
([LICENSE](LICENSE)).

File and folder icons and their associations are imported unmodified from
[Material Icon Theme](https://github.com/material-extensions/vscode-material-icon-theme)
v5.41.0, MIT License, © Material Extensions — see
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). They are not Noxora artwork.
Brand logos remain trademarks of their respective owners.

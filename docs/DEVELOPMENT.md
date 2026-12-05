# Development

## Setup

```sh
make setup        # .venv with the builder + dev tools, and npm ci (vsce)
```

Without Make: `python3 -m venv .venv && .venv/bin/pip install -e ".[dev]" && npm ci`.

## Commands

| Make | CLI | What it does |
|---|---|---|
| `make generate` | `python -m noxora_builder generate` | themes, folder SVGs, icon theme |
| `make validate` | `… validate` | palettes, themes, SVG safety, references, checksums, licenses |
| `make contrast` | `… check-contrast` | writes `docs/CONTRAST_REPORT.md` |
| `make build` | `… build` | generate + validate + contrast |
| `make package` | `… package` | build, `vsce package` to `dist/`, inspect the VSIX |
| `make import-material` | `… import-material` | re-import the pinned Material release |
| `make update-material VERSION= COMMIT=` | `… update-material` | explicit upstream update |
| `make lint` / `format` / `typecheck` / `test` | ruff / ruff format / mypy / pytest | |
| `make clean` | `… clean` | removes `.vsix` files and caches only |

Scripts in `scripts/` are thin wrappers around the same commands.

## Visual testing

Press <kbd>F5</kbd> (launch configuration *Extension (examples workspace)*). It
builds, then opens an Extension Development Host on `examples/`, which holds
sample files for every major language, config format and DevOps tool, plus
specialized folders. Select **Noxora Dark** and **Noxora Icons** there.

## Tests

`tests/unit` covers color math, palettes, every generator, folder rules, SVG and
mapping validation, the Material importer (with a synthetic release) and
checksum tampering. `tests/integration` checks determinism, that committed
outputs match a fresh build, representative associations and the packaged VSIX
(`-m package`, needs Node.js).

## CI

`.github/workflows/`: `ci.yml` (lint, format, types, tests), `validate.yml`,
`build.yml` (regenerates and fails on diff, packages, uploads the VSIX),
`release.yml` (on `v*` tags, creates a GitHub release) and `publish.yml`
(manual only; needs `VSCE_PAT` and optionally `OVSX_PAT` secrets in a
`marketplace` environment).

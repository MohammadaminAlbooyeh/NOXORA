# Icon theme

`icons/noxora-icon-theme.json` combines two independent parts.

## File icons — Material Icon Theme (imported, unmodified)

- Source: Material Icon Theme **5.41.0**, commit `fc676cab6b20f7db908c22bebc518a51349bf8e0`,
  pinned in `upstream/material-icon-theme/version.lock.json` together with the
  SHA-256 of the released `.vsix`.
- `import-material` copies every SVG referenced by a file association
  byte-for-byte to `icons/material/` and writes:
  - `mappings/material/*.json` — file extensions, file names, language ids, light variants
  - `upstream/material-icon-theme/checksums.json`, `asset-manifest.json`, `import-report.json`, `LICENSE`
- All 1,393 extension, 2,158 file-name and 200 language-id associations of the
  release are preserved, including the light-theme variants. Upstream folder
  associations (4,694) are intentionally skipped.
- `validate` fails if any imported SVG differs from its recorded checksum.
- `mappings/custom/overrides.json` can override a file association with another
  existing Material icon; it is empty.

### Updating Material

Updates are never automatic:

```sh
python -m noxora_builder update-material --version X.Y.Z --commit <tag commit sha>
```

This rewrites the lock with the new artifact checksum, re-imports, and lists
added, removed and changed icons in `import-report.json`. Review that report,
compare icons visually, run the tests and record the update in CHANGELOG.md.

## Folder icons — Noxora (original)

Rendered by `generate-folders` from `templates/*.template.svg` with colors from
`palettes/folders.json` and names from `mappings/custom/folder-aliases.json`.
Each category has closed and opened variants; the root folder has its own pair
(marked with a small ring). Unknown folders use Desert Sand `#C5B28D`.

| Category | Color | Folder names |
|---|---|---|
| Source | `#7095B5` | src, source, sources |
| Services | `#7095B5` | service, services |
| API | `#80B8C2` | api, apis, routes, endpoints |
| Tests | `#94B59A` | test, tests, spec, specs, `__tests__` |
| Docs | `#E5B567` | doc, docs, documentation |
| Config | `#8C949E` | config, configs, configuration, settings |
| Database | `#529E9A` | db, database, databases, migrations |
| Security | `#C58B62` | security, auth, authentication, certificates, certs |
| Assets | `#AD98C4` | assets, images, media, static, resources |
| Utilities | `#8C949E` | utils, utilities, helpers, common |
| Build | `#BFA070` | build, dist, target, out |
| Scripts | `#C5B28D` | scripts, bin |
| Docker | `#2496ED` | docker |
| Kubernetes | `#326CE5` | kubernetes, k8s |
| Terraform | `#844FBA` | terraform |
| GitHub | `#B0B0B0` | .github |

## Known limitations

- VS Code chooses file icons from file names, extensions and language ids only;
  it cannot detect frameworks from file contents.
- Generic `.sql` and `.yaml` files keep Material's generic icons by design.

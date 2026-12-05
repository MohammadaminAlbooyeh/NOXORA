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

## Folder icons — Noxora Crimson Steel (original)

Rendered by `generate-folders` from `templates/*.template.svg` with colors from
`palettes/folders.json` and names from `mappings/custom/folder-aliases.json`.
Each category has closed and opened variants; the root folder has its own pair
(marked with a small ring). Unknown folders use Crimson Steel `#8794A5`.

| Category | Color | Folder names |
|---|---|---|
| Source | `#82CFFF` | src, source, sources |
| Services | `#82CFFF` | service, services |
| API | `#89DDFF` | api, apis, routes, endpoints |
| Tests | `#C3E88D` | test, tests, spec, specs, `__tests__` |
| Docs | `#FFCB6B` | doc, docs, documentation |
| Config | `#F07178` | config, configs, configuration, settings |
| Database | `#89DDFF` | db, database, databases, migrations |
| Security | `#D98B9E` | security, auth, authentication, certificates, certs |
| Assets | `#BB9AF7` | assets, images, media, static, resources |
| Utilities | `#A0AAB8` | utils, utilities, helpers, common |
| Build | `#D5B778` | build, dist, target, out |
| Scripts | `#8794A5` | scripts, bin |
| Docker | `#2496ED` | docker |
| Kubernetes | `#326CE5` | kubernetes, k8s |
| Terraform | `#844FBA` | terraform |
| GitHub | `#B0B0B0` | .github |

## Known limitations

- VS Code chooses file icons from file names, extensions and language ids only;
  it cannot detect frameworks from file contents.
- Generic `.sql` and `.yaml` files keep Material's generic icons by design.

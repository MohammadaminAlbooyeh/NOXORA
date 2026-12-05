# Icon theme

`icons/noxora-icon-theme.json` is built entirely from Material Icon Theme:
both file and folder icons are the original upstream SVGs, unmodified.

## Source

- Material Icon Theme **5.41.0**, commit `fc676cab6b20f7db908c22bebc518a51349bf8e0`,
  pinned in `upstream/material-icon-theme/version.lock.json` together with the
  SHA-256 of the released `.vsix`.
- `import-material` copies every SVG referenced by an association byte-for-byte
  to `icons/material/` (1,201 icons) and writes:
  - `mappings/material/*.json` — file extensions, file names, language ids,
    folder names (closed and expanded), root folder names, defaults and light variants
  - `upstream/material-icon-theme/checksums.json`, `asset-manifest.json`, `import-report.json`, `LICENSE`
- All associations of the release are preserved: 1,393 extensions, 2,158 file
  names, 200 language ids and 4,694 folder names (544 specialized folder icons,
  each with an open variant), plus Material's default and root folder icons.
- `validate` fails if any imported SVG differs from its recorded checksum.
- `mappings/custom/overrides.json` can override a file association with another
  existing Material icon; it is empty.

## Updating Material

Updates are never automatic:

```sh
python -m noxora_builder update-material --version X.Y.Z --commit <tag commit sha>
```

This rewrites the lock with the new artifact checksum, re-imports, and lists
added, removed and changed icons in `import-report.json`. Review that report,
compare icons visually, run the tests and record the update in CHANGELOG.md.

## Known limitations

- VS Code chooses file icons from file names, extensions and language ids only;
  it cannot detect frameworks from file contents.
- Generic `.sql` and `.yaml` files keep Material's generic icons by design.

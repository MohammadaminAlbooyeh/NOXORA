# Contributing

1. `make setup`, then make your change.
2. Colors live only in `palettes/`; never edit `themes/*.json` or
   `icons/noxora-icon-theme.json` by hand — run `make generate`.
3. Never edit files in `icons/material/`. Wrong file icon? Check Material Icon
   Theme upstream first; local overrides go in `mappings/custom/overrides.json`.
4. Run `make lint typecheck test build` and commit the regenerated files.
5. Changing an approved palette color needs explicit sign-off from the owner.

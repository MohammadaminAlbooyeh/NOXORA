# Publishing

Publishing needs an explicit owner decision. Before the first release:

1. Approve the product name and the Marketplace publisher id (`publisher` in
   `package.json` is currently `noxora`, not yet registered).
2. Complete the licensing review (see `THIRD_PARTY_NOTICES.md`): Material icons
   are MIT, but brand logos remain their owners' trademarks.
3. Capture real screenshots into `assets/screenshots/` and add them to the README.
4. Install `dist/noxora-<version>.vsix` in a clean VS Code profile and activate
   both themes independently.

Then:

1. Create a publisher at <https://marketplace.visualstudio.com/manage> and an
   Azure DevOps PAT with *Marketplace → Manage*.
2. Store it as `VSCE_PAT` (and `OVSX_PAT` for Open VSX) in the `marketplace`
   environment of the GitHub repository.
3. Tag the release (`git tag v0.1.1 && git push --tags`) — `release.yml` builds
   and attaches the VSIX to a GitHub release.
4. Run the **Publish** workflow manually.

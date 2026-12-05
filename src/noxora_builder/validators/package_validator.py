"""Inspect a built .vsix for required and forbidden content."""

from __future__ import annotations

import json
import posixpath
import zipfile
from pathlib import Path

REQUIRED = (
    "extension/package.json",
    "extension/themes/noxora-dark-color-theme.json",
    "extension/icons/noxora-icon-theme.json",
    "extension/icons/material/LICENSE.txt",
    "extension/README.md",
    "extension/CHANGELOG.md",
    "extension/LICENSE.txt",
    "extension/THIRD_PARTY_NOTICES.md",
)
FORBIDDEN_PREFIXES = (
    "extension/src/",
    "extension/tests/",
    "extension/scripts/",
    "extension/upstream/",
    "extension/mappings/",
    "extension/palettes/",
    "extension/.venv/",
    "extension/examples/",
)


def validate_vsix(vsix: Path) -> list[str]:
    problems: list[str] = []
    with zipfile.ZipFile(vsix) as z:
        names = set(z.namelist())
        lowered = {n.lower() for n in names}  # vsce lower-cases readme.md and changelog.md
        for req in REQUIRED:
            if req.lower() not in lowered:
                problems.append(f"vsix: missing {req}")
        for name in names:
            if name.startswith(FORBIDDEN_PREFIXES):
                problems.append(f"vsix: should not contain {name}")
        theme = json.loads(z.read("extension/icons/noxora-icon-theme.json"))
        for icon_id, definition in theme["iconDefinitions"].items():
            path = posixpath.normpath(posixpath.join("extension/icons", definition["iconPath"]))
            if path not in names:
                problems.append(f"vsix: {icon_id} asset {path} not packaged")
    return problems

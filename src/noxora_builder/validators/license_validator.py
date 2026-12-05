from __future__ import annotations

from noxora_builder.config import Paths
from noxora_builder.utils.json_utils import read_json


def validate_licenses(paths: Paths) -> list[str]:
    problems: list[str] = []
    upstream = paths.upstream / "LICENSE"
    bundled = paths.material_icons / "LICENSE.txt"
    if not upstream.is_file():
        problems.append("upstream/material-icon-theme/LICENSE is missing")
    elif "MIT License" not in upstream.read_text(encoding="utf-8"):
        problems.append("upstream Material license is not the expected MIT license")
    if not bundled.is_file():
        problems.append("icons/material/LICENSE.txt is missing (must ship with the icons)")
    elif upstream.is_file() and bundled.read_bytes() != upstream.read_bytes():
        problems.append("icons/material/LICENSE.txt differs from the upstream license")
    manifest = read_json(paths.upstream / "asset-manifest.json")
    for asset in manifest["assets"]:
        if not asset.get("license") or asset.get("modified") is not False:
            problems.append(f"asset-manifest: {asset['filename']} lacks a license or is marked modified")
    notices = paths.root / "THIRD_PARTY_NOTICES.md"
    if not notices.is_file() or "Material Icon Theme" not in notices.read_text(encoding="utf-8"):
        problems.append("THIRD_PARTY_NOTICES.md must credit Material Icon Theme")
    if not (paths.root / "LICENSE").is_file():
        problems.append("project LICENSE is missing")
    return problems

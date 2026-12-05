"""Import file icons and associations from a pinned Material Icon Theme release.

The importer reads the released .vsix (the effective, generated upstream icon
theme), copies every SVG referenced by a file association byte-for-byte, and
records a version lock, an asset manifest, checksums and an import report.
Folder associations are deliberately not imported: Noxora ships its own folders.
"""

from __future__ import annotations

import io
import json
import logging
import posixpath
import shutil
import urllib.request
import zipfile
from datetime import UTC, datetime
from pathlib import Path
from typing import Any

from noxora_builder.config import Paths
from noxora_builder.exceptions import ChecksumError
from noxora_builder.utils.hashing import sha256_bytes
from noxora_builder.utils.json_utils import read_json, write_json

log = logging.getLogger(__name__)

SECTIONS = {
    "fileExtensions": "file-extensions.json",
    "fileNames": "file-names.json",
    "languageIds": "language-ids.json",
}
URL = "https://open-vsx.org/api/PKief/material-icon-theme/{v}/file/PKief.material-icon-theme-{v}.vsix"
REPOSITORY = "https://github.com/material-extensions/vscode-material-icon-theme"


def read_lock(paths: Paths) -> dict[str, Any]:
    lock: dict[str, Any] = read_json(paths.upstream / "version.lock.json")
    return lock


def fetch_vsix(version: str, local: Path | None = None) -> bytes:
    if local is not None:
        return local.read_bytes()
    url = URL.format(v=version)
    log.info("downloading %s", url)
    with urllib.request.urlopen(url, timeout=120) as response:  # noqa: S310 - fixed https URL
        data: bytes = response.read()
    return data


def import_material(paths: Paths, data: bytes, lock: dict[str, Any]) -> dict[str, Any]:
    """Import a verified release. `lock` must describe exactly this artifact."""
    digest = sha256_bytes(data)
    if digest != lock["artifact_sha256"]:
        raise ChecksumError(f"artifact sha256 {digest} does not match lock {lock['artifact_sha256']}")

    archive = zipfile.ZipFile(io.BytesIO(data))
    manifest: dict[str, Any] = json.loads(archive.read("extension/dist/material-icons.json"))
    light: dict[str, Any] = manifest.get("light", {})

    used: set[str] = {manifest["file"]}
    for sec in SECTIONS:
        used |= set(manifest[sec].values())
        used |= set(light.get(sec, {}).values())
    if isinstance(light.get("file"), str):
        used.add(light["file"])

    previous: dict[str, str] = {}
    checksum_file = paths.upstream / "checksums.json"
    if checksum_file.exists():
        previous = read_json(checksum_file)

    if paths.material_icons.exists():
        shutil.rmtree(paths.material_icons)
    paths.material_icons.mkdir(parents=True)

    definitions: dict[str, str] = {}
    assets: list[dict[str, Any]] = []
    checksums: dict[str, str] = {}
    for icon_id in sorted(used):
        source = posixpath.normpath(posixpath.join("extension/dist", manifest["iconDefinitions"][icon_id]["iconPath"]))
        filename = posixpath.basename(source)
        content = archive.read(source)
        (paths.material_icons / filename).write_bytes(content)
        definitions[icon_id] = filename
        if filename not in checksums:
            checksums[filename] = sha256_bytes(content)
            assets.append(
                {
                    "filename": filename,
                    "source": source.removeprefix("extension/"),
                    "destination": f"icons/material/{filename}",
                    "sha256": checksums[filename],
                    "license": "MIT",
                    "copyright": "Copyright (c) Material Extensions",
                    "modified": False,
                }
            )

    license_text = archive.read("extension/LICENSE.txt")
    (paths.upstream / "LICENSE").write_bytes(license_text)
    (paths.material_icons / "LICENSE.txt").write_bytes(license_text)

    mapping_dir = paths.mappings / "material"
    for sec, filename in SECTIONS.items():
        write_json(mapping_dir / filename, dict(sorted(manifest[sec].items())))
    write_json(mapping_dir / "icon-definitions.json", definitions)
    light_out: dict[str, Any] = {sec: dict(sorted(light[sec].items())) for sec in SECTIONS if sec in light}
    if isinstance(light.get("file"), str):
        light_out["file"] = light["file"]
    write_json(mapping_dir / "light.json", light_out)
    write_json(mapping_dir / "defaults.json", {"file": manifest["file"]})

    write_json(paths.upstream / "checksums.json", dict(sorted(checksums.items())))
    write_json(
        paths.upstream / "asset-manifest.json",
        {
            "upstream": {"version": lock["version"], "commit": lock["commit"], "repository": REPOSITORY},
            "assets": assets,
        },
    )
    report = {
        "version": lock["version"],
        "commit": lock["commit"],
        "imported_at": datetime.now(UTC).strftime("%Y-%m-%d"),
        "icons": len(definitions),
        "files": len(checksums),
        "associations": {sec: len(manifest[sec]) for sec in SECTIONS},
        "folder_associations_skipped": len(manifest.get("folderNames", {})),
        "added": sorted(set(checksums) - set(previous)),
        "removed": sorted(set(previous) - set(checksums)),
        "changed": sorted(f for f in checksums if f in previous and previous[f] != checksums[f]),
    }
    write_json(paths.upstream / "import-report.json", report)
    return report


def update_lock(paths: Paths, version: str, commit: str, data: bytes) -> dict[str, Any]:
    lock = {
        "name": "Material Icon Theme",
        "repository": REPOSITORY,
        "version": version,
        "commit": commit,
        "artifact": URL.format(v=version),
        "artifact_sha256": sha256_bytes(data),
        "license": "MIT",
        "asset_manifest": "asset-manifest.json",
        "checksums": "checksums.json",
    }
    write_json(paths.upstream / "version.lock.json", lock)
    return lock

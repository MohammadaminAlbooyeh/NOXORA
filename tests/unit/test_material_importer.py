import io
import json
import zipfile

import pytest

from noxora_builder.config import Paths
from noxora_builder.exceptions import ChecksumError
from noxora_builder.importers import material
from noxora_builder.utils.hashing import sha256_bytes
from noxora_builder.validators.checksum_validator import validate_checksums

FOLDER_SVG = b'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 32 32"><path fill="#90a4ae" d="M1 1h2"/></svg>'
PY_SVG = b'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16"><path fill="#0288d1" d="M1 1h2"/></svg>'


def fake_vsix() -> bytes:
    manifest = {
        "iconDefinitions": {
            "python": {"iconPath": "./../icons/python.svg"},
            "file": {"iconPath": "./../icons/file.svg"},
            "folder-src": {"iconPath": "./../icons/folder-src.svg"},
            "folder": {"iconPath": "./../icons/folder.svg"},
            "folder-open": {"iconPath": "./../icons/folder-open.svg"},
            "folder-unused": {"iconPath": "./../icons/folder-unused.svg"},
        },
        "file": "file",
        "folder": "folder",
        "folderExpanded": "folder-open",
        "rootFolder": "folder",
        "rootFolderExpanded": "folder-open",
        "fileExtensions": {"py": "python"},
        "fileNames": {},
        "languageIds": {"python": "python"},
        "folderNames": {"src": "folder-src"},
        "light": {},
    }
    buf = io.BytesIO()
    with zipfile.ZipFile(buf, "w") as z:
        z.writestr("extension/dist/material-icons.json", json.dumps(manifest))
        z.writestr("extension/icons/python.svg", PY_SVG)
        z.writestr("extension/icons/file.svg", b"<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 1 1'/>")
        for name in ("folder-src", "folder", "folder-open", "folder-unused"):
            z.writestr(f"extension/icons/{name}.svg", FOLDER_SVG)
        z.writestr("extension/LICENSE.txt", b"The MIT License (MIT)\nMIT License")
    return buf.getvalue()


def lock_for(data: bytes) -> dict[str, str]:
    return {"version": "1.0.0", "commit": "abc", "artifact_sha256": sha256_bytes(data)}


def test_checksum_mismatch_is_rejected(workspace: Paths) -> None:
    data = fake_vsix()
    with pytest.raises(ChecksumError):
        material.import_material(workspace, data, {**lock_for(data), "artifact_sha256": "0" * 64})


def test_import_preserves_bytes_and_imports_folders(workspace: Paths) -> None:
    data = fake_vsix()
    (workspace.upstream / "checksums.json").unlink()
    report = material.import_material(workspace, data, lock_for(data))
    assert (workspace.material_icons / "python.svg").read_bytes() == PY_SVG
    assert (workspace.material_icons / "folder-src.svg").read_bytes() == FOLDER_SVG
    assert not (workspace.material_icons / "folder-unused.svg").exists()  # unreferenced upstream asset
    assert report["associations"]["folderNames"] == 1
    folders = json.loads((workspace.mappings / "material" / "folder-names.json").read_text())
    assert folders == {"src": "folder-src"}
    defaults = json.loads((workspace.mappings / "material" / "defaults.json").read_text())
    assert defaults["folder"] == "folder" and defaults["rootFolderExpanded"] == "folder-open"
    manifest = json.loads((workspace.upstream / "asset-manifest.json").read_text())
    assert {a["filename"] for a in manifest["assets"]} == {
        "python.svg",
        "file.svg",
        "folder-src.svg",
        "folder.svg",
        "folder-open.svg",
    }
    assert all(a["modified"] is False for a in manifest["assets"])


def test_import_report_lists_removed_assets(workspace: Paths) -> None:
    data = fake_vsix()
    report = material.import_material(workspace, data, lock_for(data))
    assert "python.svg" not in report["removed"]
    assert len(report["removed"]) > 1100  # the real 5.41.0 set replaced by the 2-icon fake


def test_tampered_asset_is_detected(repo: Paths, workspace: Paths) -> None:
    assert validate_checksums(workspace) == []
    (workspace.material_icons / "python.svg").write_bytes(b"<svg/>")
    assert any("python.svg differs" in p for p in validate_checksums(workspace))

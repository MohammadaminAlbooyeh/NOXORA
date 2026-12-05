"""Merge imported Material file associations with the custom folder system."""

from __future__ import annotations

from typing import Any

from noxora_builder.config import Paths
from noxora_builder.generators.folder_icons import FolderSet
from noxora_builder.utils.json_utils import read_json, write_json

SECTIONS = ("fileExtensions", "fileNames", "languageIds")
MATERIAL_FILES = {
    "fileExtensions": "file-extensions.json",
    "fileNames": "file-names.json",
    "languageIds": "language-ids.json",
}


def load_material_mappings(paths: Paths) -> dict[str, Any]:
    base = paths.mappings / "material"
    data: dict[str, Any] = {sec: read_json(base / f) for sec, f in MATERIAL_FILES.items()}
    data["iconDefinitions"] = read_json(base / "icon-definitions.json")
    data["light"] = read_json(base / "light.json")
    data["defaults"] = read_json(base / "defaults.json")
    return data


def build_icon_theme(paths: Paths, folders: FolderSet) -> dict[str, Any]:
    material = load_material_mappings(paths)
    overrides: dict[str, Any] = read_json(paths.mappings / "custom" / "overrides.json")
    material_defs: dict[str, str] = material["iconDefinitions"]  # id -> filename

    definitions: dict[str, dict[str, str]] = dict(folders.definitions)
    for icon_id, filename in material_defs.items():
        if icon_id in definitions:
            raise ValueError(f"icon id collision between Material and custom folders: {icon_id}")
        definitions[icon_id] = {"iconPath": f"./material/{filename}"}

    theme: dict[str, Any] = {
        "iconDefinitions": dict(sorted(definitions.items())),
        "file": material["defaults"]["file"],
        "folder": "_folder",
        "folderExpanded": "_folder_open",
        "rootFolder": "_folder_root",
        "rootFolderExpanded": "_folder_root_open",
        "folderNames": folders.folder_names,
        "folderNamesExpanded": folders.folder_names_expanded,
        "rootFolderNames": {},
        "rootFolderNamesExpanded": {},
    }
    for sec in SECTIONS:
        merged = dict(material[sec])
        merged.update(overrides.get(sec, {}))
        theme[sec] = merged
    theme["light"] = material["light"]
    theme["hidesExplorerArrows"] = False
    return theme


def write_icon_theme(paths: Paths, theme: dict[str, Any]) -> bool:
    return write_json(paths.icon_theme, theme)

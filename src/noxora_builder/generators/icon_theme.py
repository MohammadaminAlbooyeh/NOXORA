"""Build the icon theme from the imported Material associations.

File and folder icons are both the original Material Icon Theme assets;
the only local input is the optional, explicitly approved overrides file.
"""

from __future__ import annotations

from typing import Any

from noxora_builder.config import Paths
from noxora_builder.importers.material import DEFAULTS, SECTIONS
from noxora_builder.utils.json_utils import read_json, write_json


def load_material_mappings(paths: Paths) -> dict[str, Any]:
    base = paths.mappings / "material"
    data: dict[str, Any] = {sec: read_json(base / f) for sec, f in SECTIONS.items()}
    data["iconDefinitions"] = read_json(base / "icon-definitions.json")
    data["light"] = read_json(base / "light.json")
    data["defaults"] = read_json(base / "defaults.json")
    return data


def build_icon_theme(paths: Paths) -> dict[str, Any]:
    material = load_material_mappings(paths)
    overrides: dict[str, Any] = read_json(paths.mappings / "custom" / "overrides.json")
    definitions = {
        icon_id: {"iconPath": f"./material/{filename}"}
        for icon_id, filename in sorted(material["iconDefinitions"].items())
    }
    theme: dict[str, Any] = {"iconDefinitions": definitions}
    for key in DEFAULTS:
        theme[key] = material["defaults"][key]
    for sec in SECTIONS:
        merged = dict(material[sec])
        merged.update(overrides.get(sec, {}))
        theme[sec] = merged
    theme["light"] = material["light"]
    theme["hidesExplorerArrows"] = material["defaults"]["hidesExplorerArrows"]
    return theme


def write_icon_theme(paths: Paths, theme: dict[str, Any]) -> bool:
    return write_json(paths.icon_theme, theme)

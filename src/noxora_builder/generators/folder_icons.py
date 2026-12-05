"""Custom Crimson Steel folder icons, rendered from SVG templates."""

from __future__ import annotations

from dataclasses import dataclass
from typing import Any

from noxora_builder.config import Palette, Paths
from noxora_builder.utils.json_utils import read_json

# Palette category -> file slug (the approved filenames use "src" for source).
SLUG = {"source": "src"}


@dataclass(frozen=True)
class FolderSet:
    files: dict[str, str]  # filename -> SVG text
    definitions: dict[str, dict[str, str]]  # icon id -> {"iconPath": ...}
    folder_names: dict[str, str]
    folder_names_expanded: dict[str, str]


def _template(paths: Paths, name: str) -> str:
    return (paths.templates / name).read_text(encoding="utf-8")


def build_folders(paths: Paths, p: Palette) -> FolderSet:
    colors = p["folders"]
    ink = p["accent"]["foregroundOnAccent"]
    closed, opened = _template(paths, "folder.template.svg"), _template(paths, "folder-open.template.svg")
    root, root_open = _template(paths, "folder-root.template.svg"), _template(paths, "folder-root-open.template.svg")
    label_tpl = _template(paths, "folder-label.template.svg")
    aliases: dict[str, Any] = read_json(paths.mappings / "custom" / "folder-aliases.json")

    files: dict[str, str] = {
        "folder.svg": closed.format(color=colors["default"], overlay=""),
        "folder-open.svg": opened.format(color=colors["default"], overlay=""),
        "folder-root.svg": root.format(color=colors["root"], ink=ink),
        "folder-root-open.svg": root_open.format(color=colors["root"], ink=ink),
    }
    defs = {
        "_folder": "folder.svg",
        "_folder_open": "folder-open.svg",
        "_folder_root": "folder-root.svg",
        "_folder_root_open": "folder-root-open.svg",
    }
    names: dict[str, str] = {}
    expanded: dict[str, str] = {}
    for category, spec in aliases.items():
        if category not in colors:
            raise KeyError(f"folder category '{category}' has no color in palettes/folders.json")
        slug = SLUG.get(category, category)
        overlay = label_tpl.format(ink=ink, label=spec["label"])
        files[f"folder-{slug}.svg"] = closed.format(color=colors[category], overlay=overlay)
        files[f"folder-{slug}-open.svg"] = opened.format(color=colors[category], overlay=overlay)
        defs[f"_folder_{slug}"] = f"folder-{slug}.svg"
        defs[f"_folder_{slug}_open"] = f"folder-{slug}-open.svg"
        for name in spec["names"]:
            if name in names:
                raise ValueError(f"folder name '{name}' is assigned to more than one category")
            names[name] = f"_folder_{slug}"
            expanded[name] = f"_folder_{slug}_open"

    return FolderSet(
        files=files,
        definitions={k: {"iconPath": f"./folders/{v}"} for k, v in sorted(defs.items())},
        folder_names=dict(sorted(names.items())),
        folder_names_expanded=dict(sorted(expanded.items())),
    )


def write_folders(paths: Paths, folders: FolderSet) -> list[str]:
    out = paths.folder_icons
    out.mkdir(parents=True, exist_ok=True)
    for stale in out.glob("*.svg"):
        if stale.name not in folders.files:
            stale.unlink()
    written = []
    for name, text in sorted(folders.files.items()):
        target = out / name
        if not target.exists() or target.read_text(encoding="utf-8") != text:
            target.write_text(text, encoding="utf-8")
            written.append(name)
    return written

"""Validate the icon theme JSON, every referenced asset and SVG safety."""

from __future__ import annotations

import re
import xml.etree.ElementTree as ET
from pathlib import Path
from typing import Any

SVG_NS = "{http://www.w3.org/2000/svg}"
ASSOCIATIONS = (
    "fileExtensions",
    "fileNames",
    "languageIds",
    "folderNames",
    "folderNamesExpanded",
    "rootFolderNames",
    "rootFolderNamesExpanded",
)
SINGLE = ("file", "folder", "folderExpanded", "rootFolder", "rootFolderExpanded")
EXTERNAL_REF = re.compile(r"""(?:href|src)\s*=\s*["'](?:https?:|//|file:)""", re.IGNORECASE)


def validate_svg(path: Path) -> list[str]:
    problems: list[str] = []
    try:
        raw = path.read_bytes()
        root = ET.fromstring(raw)  # noqa: S314 - repository and pinned upstream files; expat >= 2.4 blocks entity expansion attacks
    except (OSError, ET.ParseError) as exc:
        return [f"{path.name}: invalid SVG/XML ({exc})"]
    if root.tag not in ("svg", f"{SVG_NS}svg"):
        problems.append(f"{path.name}: root element is {root.tag}, not svg")
    if "viewBox" not in root.attrib and not ("width" in root.attrib and "height" in root.attrib):
        problems.append(f"{path.name}: has neither viewBox nor width/height")
    for el in root.iter():
        tag = el.tag.split("}")[-1]
        if tag in ("script", "foreignObject"):
            problems.append(f"{path.name}: contains <{tag}>")
        if any(k.lower().startswith("on") for k in el.attrib):
            problems.append(f"{path.name}: contains an event handler attribute")
    if EXTERNAL_REF.search(raw.decode("utf-8", errors="replace")):
        problems.append(f"{path.name}: references an external resource")
    return problems


def referenced_ids(theme: dict[str, Any]) -> set[str]:
    ids = {theme[k] for k in SINGLE if k in theme}
    for sec in ASSOCIATIONS:
        ids |= set(theme.get(sec, {}).values())
    light = theme.get("light", {})
    for sec in ASSOCIATIONS:
        ids |= set(light.get(sec, {}).values())
    if isinstance(light.get("file"), str):
        ids.add(light["file"])
    return ids


def validate_icon_theme(theme: dict[str, Any], theme_dir: Path, check_svgs: bool = True) -> list[str]:
    problems: list[str] = []
    defs: dict[str, dict[str, str]] = theme.get("iconDefinitions", {})
    for key in SINGLE:
        if key not in theme:
            problems.append(f"icon theme: missing '{key}'")
    for icon_id in sorted(referenced_ids(theme) - set(defs)):
        problems.append(f"icon theme: referenced icon '{icon_id}' has no definition")
    seen_paths: set[Path] = set()
    for icon_id, definition in defs.items():
        target = (theme_dir / definition["iconPath"]).resolve()
        if not target.is_file():
            problems.append(f"icon theme: {icon_id} -> missing asset {definition['iconPath']}")
        elif check_svgs and target not in seen_paths:
            seen_paths.add(target)
            problems.extend(validate_svg(target))
    for sec in ("folderNames", "folderNamesExpanded"):
        if set(theme.get(sec, {})) != set(theme.get("folderNames", {})):
            problems.append("icon theme: folderNames and folderNamesExpanded cover different folders")
            break
    return problems

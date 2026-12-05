from __future__ import annotations

from noxora_builder.config import Palette, Paths
from noxora_builder.utils.json_utils import read_json


def combined_palette(p: Palette) -> dict[str, dict[str, str]]:
    return {name: dict(colors) for name, colors in p.items()}


def validate_palette(paths: Paths, p: Palette) -> list[str]:
    problems: list[str] = []
    combined = paths.palettes / "palette.json"
    if not combined.exists():
        problems.append("palettes/palette.json is missing (run generate)")
    elif read_json(combined) != combined_palette(p):
        problems.append("palettes/palette.json is out of date with its source palettes (run generate)")
    required = {
        "syntax": {"keywords", "functions", "strings", "numbers", "types", "comments", "variables"},
        "background": {"editor", "sidebar", "activityBar", "terminal", "titleBar", "statusBar", "activeTab"},
        "folders": {"default", "root"},
    }
    for group, keys in required.items():
        missing = keys - set(p[group])
        if missing:
            problems.append(f"palettes/{group}.json is missing {sorted(missing)}")
    return problems

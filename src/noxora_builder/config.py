"""Repository paths and palette loading."""

from __future__ import annotations

from dataclasses import dataclass
from pathlib import Path
from typing import Any

from noxora_builder.exceptions import PaletteError
from noxora_builder.utils.colors import is_hex_color
from noxora_builder.utils.json_utils import read_json

PALETTE_FILES = ("background", "syntax", "accent", "semantic", "terminal", "highlights", "folders")
NON_COLOR_KEYS = {"name"}


@dataclass(frozen=True)
class Paths:
    root: Path

    @property
    def palettes(self) -> Path:
        return self.root / "palettes"

    @property
    def templates(self) -> Path:
        return self.root / "templates"

    @property
    def themes(self) -> Path:
        return self.root / "themes"

    @property
    def icons(self) -> Path:
        return self.root / "icons"

    @property
    def material_icons(self) -> Path:
        return self.icons / "material"

    @property
    def folder_icons(self) -> Path:
        return self.icons / "folders"

    @property
    def icon_theme(self) -> Path:
        return self.icons / "noxora-icon-theme.json"

    @property
    def mappings(self) -> Path:
        return self.root / "mappings"

    @property
    def upstream(self) -> Path:
        return self.root / "upstream" / "material-icon-theme"

    @property
    def docs(self) -> Path:
        return self.root / "docs"

    @property
    def dist(self) -> Path:
        return self.root / "dist"


def default_paths() -> Paths:
    return Paths(Path(__file__).resolve().parents[2])


Palette = dict[str, dict[str, str]]


def load_palette(paths: Paths) -> Palette:
    """Load every authoritative palette file and validate its colors."""
    palette: Palette = {}
    for name in PALETTE_FILES:
        file = paths.palettes / f"{name}.json"
        if not file.exists():
            raise PaletteError(f"missing palette file: {file}")
        data: dict[str, Any] = read_json(file)
        colors: dict[str, str] = {}
        for key, value in data.items():
            if key in NON_COLOR_KEYS:
                continue
            if not isinstance(value, str) or not is_hex_color(value):
                raise PaletteError(f"{file.name}: '{key}' is not a hex color: {value!r}")
            colors[key] = value.upper()
        palette[name] = colors
    return palette


def load_typography(paths: Paths) -> dict[str, Any]:
    data: dict[str, Any] = read_json(paths.palettes / "typography.json")
    return data

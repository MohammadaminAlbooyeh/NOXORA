import json

import pytest

from noxora_builder.config import Paths, load_palette
from noxora_builder.exceptions import PaletteError
from noxora_builder.validators.palette_validator import validate_palette

APPROVED_SYNTAX = {
    "keywords": "#F07178",
    "functions": "#82CFFF",
    "strings": "#C3E88D",
    "numbers": "#FFCB6B",
    "types": "#89DDFF",
    "comments": "#888888",
    "variables": "#E4E4E4",
}
APPROVED_BACKGROUND = {
    "editor": "#121212",
    "sidebar": "#101010",
    "activityBar": "#0D0D0D",
    "terminal": "#0D0D0D",
    "titleBar": "#080B10",
    "statusBar": "#080B10",
    "activeTab": "#161616",
}


def test_approved_palettes(palette) -> None:
    assert APPROVED_SYNTAX.items() <= palette["syntax"].items()
    assert APPROVED_BACKGROUND.items() <= palette["background"].items()
    assert palette["accent"]["primary"] == "#9AD5F5"
    assert "folders" not in palette  # folders come from Material, not a palette


def test_invalid_color_is_rejected(workspace: Paths) -> None:
    file = workspace.palettes / "syntax.json"
    data = json.loads(file.read_text())
    data["keywords"] = "crimson"
    file.write_text(json.dumps(data))
    with pytest.raises(PaletteError, match="keywords"):
        load_palette(workspace)


def test_missing_palette_file(workspace: Paths) -> None:
    (workspace.palettes / "terminal.json").unlink()
    with pytest.raises(PaletteError, match="terminal.json"):
        load_palette(workspace)


def test_stale_combined_palette_detected(workspace: Paths) -> None:
    p = load_palette(workspace)
    (workspace.palettes / "palette.json").write_text("{}")
    assert any("out of date" in x for x in validate_palette(workspace, p))

"""Assemble the Noxora Dark color theme and the derived Noxora Light theme."""

from __future__ import annotations

import json
import re
from typing import Any

from noxora_builder.config import Palette, Paths
from noxora_builder.generators.semantic_tokens import semantic_tokens
from noxora_builder.generators.textmate_tokens import textmate_tokens
from noxora_builder.generators.workbench_colors import workbench_colors
from noxora_builder.utils.colors import to_light
from noxora_builder.utils.json_utils import write_json

DARK_FILE = "noxora-dark-color-theme.json"
LIGHT_FILE = "noxora-light-color-theme.json"
COLOR = re.compile(r"#[0-9A-Fa-f]{6}(?:[0-9A-Fa-f]{2})?")

# On solid accent backgrounds the light theme needs light text.
LIGHT_ON_ACCENT = (
    "button.foreground",
    "activityBarBadge.foreground",
    "badge.foreground",
    "statusBarItem.remoteForeground",
    "extensionButton.prominentForeground",
    "extensionBadge.remoteForeground",
    "radio.activeForeground",
    "statusBarItem.errorForeground",
    "statusBarItem.warningForeground",
    "statusBar.debuggingForeground",
)


def dark_theme(p: Palette) -> dict[str, Any]:
    return {
        "$schema": "vscode://schemas/color-theme",
        "name": "Noxora Dark",
        "type": "dark",
        "semanticHighlighting": True,
        "colors": workbench_colors(p),
        "tokenColors": textmate_tokens(p),
        "semanticTokenColors": semantic_tokens(p),
    }


def light_theme(dark: dict[str, Any], p: Palette) -> dict[str, Any]:
    text = COLOR.sub(lambda m: to_light(m.group(0).upper()), json.dumps(dark))
    theme: dict[str, Any] = json.loads(text)
    theme["name"], theme["type"] = "Noxora Light", "light"
    colors = theme["colors"]
    for key in LIGHT_ON_ACCENT:
        colors[key] = "#FFFFFF"
    t = p["terminal"]
    colors["terminal.ansiBlack"] = to_light(t["ansiWhite"])
    colors["terminal.ansiWhite"] = to_light(t["ansiBrightBlack"])
    colors["terminal.ansiBrightBlack"] = to_light(t["ansiWhite"])
    colors["terminal.ansiBrightWhite"] = to_light(t["ansiBlack"])
    return theme


def generate_color_themes(paths: Paths, p: Palette) -> list[str]:
    dark = dark_theme(p)
    written = []
    if write_json(paths.themes / DARK_FILE, dark):
        written.append(DARK_FILE)
    if write_json(paths.themes / LIGHT_FILE, light_theme(dark, p)):
        written.append(LIGHT_FILE)
    return written

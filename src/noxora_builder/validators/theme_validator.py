from __future__ import annotations

from typing import Any

from noxora_builder.utils.colors import is_hex_color

REQUIRED = ("name", "type", "colors", "tokenColors", "semanticTokenColors")


def validate_color_theme(theme: dict[str, Any], label: str) -> list[str]:
    problems: list[str] = []
    for key in REQUIRED:
        if not theme.get(key):
            problems.append(f"{label}: missing or empty '{key}'")
    if theme.get("semanticHighlighting") is not True:
        problems.append(f"{label}: semanticHighlighting must be true")
    for key, value in theme.get("colors", {}).items():
        if not isinstance(value, str) or not is_hex_color(value):
            problems.append(f"{label}: colors.{key} is not a hex color: {value!r}")
    for i, rule in enumerate(theme.get("tokenColors", [])):
        if not rule.get("scope") or not rule.get("settings"):
            problems.append(f"{label}: tokenColors[{i}] needs scope and settings")
        fg = rule.get("settings", {}).get("foreground")
        if fg is not None and not is_hex_color(fg):
            problems.append(f"{label}: tokenColors[{i}] foreground {fg!r} is invalid")
    for key, value in theme.get("semanticTokenColors", {}).items():
        fg = value if isinstance(value, str) else value.get("foreground")
        if fg is not None and not is_hex_color(fg):
            problems.append(f"{label}: semanticTokenColors.{key} {fg!r} is invalid")
    return problems

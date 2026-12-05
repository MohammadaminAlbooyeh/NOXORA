"""Copper & Ice integrated terminal colors (independent of the syntax palette)."""

from __future__ import annotations

from noxora_builder.config import Palette

ANSI = ("Black", "Red", "Green", "Yellow", "Blue", "Magenta", "Cyan", "White")


def terminal_colors(p: Palette) -> dict[str, str]:
    t = p["terminal"]
    colors = {
        "terminal.background": t["background"],
        "terminal.foreground": t["foreground"],
        "terminalCursor.foreground": t["cursor"],
        "terminal.selectionBackground": t["selection"],
    }
    for name in ANSI:
        colors[f"terminal.ansi{name}"] = t[f"ansi{name}"]
        colors[f"terminal.ansiBright{name}"] = t[f"ansiBright{name}"]
    return colors

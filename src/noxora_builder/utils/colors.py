"""Color helpers: validation, alpha, WCAG contrast and light-theme derivation."""

from __future__ import annotations

import colorsys
import re

HEX = re.compile(r"^#(?:[0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$")


def is_hex_color(value: str) -> bool:
    return bool(HEX.match(value))


def with_alpha(color: str, alpha: float) -> str:
    """Return #RRGGBBAA for a #RRGGBB color and an opacity between 0 and 1."""
    if not 0 <= alpha <= 1:
        raise ValueError(f"alpha out of range: {alpha}")
    return f"{color[:7].upper()}{round(alpha * 255):02X}"


def _rgb(color: str) -> tuple[float, float, float]:
    return tuple(int(color[i : i + 2], 16) / 255 for i in (1, 3, 5))  # type: ignore[return-value]


def composite(color: str, background: str) -> str:
    """Flatten a #RRGGBBAA color onto an opaque background."""
    if len(color) == 7:
        return color.upper()
    alpha = int(color[7:9], 16) / 255
    fg, bg = _rgb(color), _rgb(background)
    mixed = (f * alpha + b * (1 - alpha) for f, b in zip(fg, bg, strict=True))
    return "#" + "".join(f"{round(c * 255):02X}" for c in mixed)


def relative_luminance(color: str) -> float:
    def channel(c: float) -> float:
        return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4

    r, g, b = (channel(c) for c in _rgb(color))
    return 0.2126 * r + 0.7152 * g + 0.0722 * b


def contrast_ratio(foreground: str, background: str) -> float:
    """WCAG 2.x contrast ratio. Translucent foregrounds are composited first."""
    fg = composite(foreground, background)
    l1, l2 = sorted((relative_luminance(fg), relative_luminance(background[:7])), reverse=True)
    return (l1 + 0.05) / (l2 + 0.05)


def to_light(color: str) -> str:
    """Map a dark-theme color to its counterpart in the derived light theme."""
    rgb, alpha = color[1:7], color[7:]
    r, g, b = (int(rgb[i : i + 2], 16) / 255 for i in (0, 2, 4))
    h, lum, s = colorsys.rgb_to_hls(r, g, b)
    if lum < 0.3:  # dark surfaces -> warm paper
        new_l = 0.975 - lum * 0.45
        s = min(s, 0.35) if s > 0.05 else 0.12
        h = h if s > 0.12 else 0.10
    elif s < 0.12:  # neutral greys -> mirrored greys
        new_l = min(0.85, max(0.15, 1.0 - lum))
    else:  # accents & syntax -> deeper readable tones
        new_l = max(0.28, min(0.42, lum - 0.38))
        s = min(1.0, s * 0.9 + 0.1)
    r, g, b = colorsys.hls_to_rgb(h, new_l, s)
    return f"#{round(r * 255):02X}{round(g * 255):02X}{round(b * 255):02X}{alpha}"

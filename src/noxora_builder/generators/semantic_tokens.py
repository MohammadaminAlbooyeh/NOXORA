"""Semantic token rules. They mirror the TextMate rules so language servers
never override the approved Crimson Ice colors with different ones."""

from __future__ import annotations

from typing import Any

from noxora_builder.config import Palette


def semantic_tokens(p: Palette) -> dict[str, Any]:
    s = p["syntax"]
    kw, fn, st, num, ty = s["keywords"], s["functions"], s["strings"], s["numbers"], s["types"]
    var, com = s["variables"], s["comments"]
    return {
        "namespace": ty,
        "class": ty,
        "interface": ty,
        "struct": ty,
        "enum": ty,
        "type": ty,
        "typeParameter": ty,
        "builtinType": ty,
        "function": fn,
        "method": fn,
        "macro": fn,
        "variable": var,
        "property": var,
        "parameter": {"foreground": var, "italic": True},
        "enumMember": num,
        "number": num,
        "decorator": {"foreground": num, "italic": True},
        "label": num,
        "keyword": kw,
        "modifier": kw,
        "selfKeyword": {"foreground": kw, "italic": True},
        "string": st,
        "regexp": ty,
        "operator": ty,
        "comment": {"foreground": com, "italic": True},
        "variable.defaultLibrary": ty,
        "function.defaultLibrary": fn,
        "*.deprecated": {"strikethrough": True},
    }

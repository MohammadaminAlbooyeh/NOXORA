from noxora_builder.generators.color_theme import dark_theme, light_theme
from noxora_builder.generators.semantic_tokens import semantic_tokens
from noxora_builder.generators.terminal_colors import terminal_colors
from noxora_builder.generators.textmate_tokens import textmate_tokens
from noxora_builder.generators.workbench_colors import workbench_colors
from noxora_builder.validators.theme_validator import validate_color_theme


def _rule(rules, name):
    return next(r for r in rules if r["name"] == name)


def test_workbench_uses_approved_values(palette) -> None:
    c = workbench_colors(palette)
    assert c["editor.background"] == "#121212"
    assert c["sideBar.background"] == "#101010"
    assert c["activityBar.background"] == "#0D0D0D"
    assert c["titleBar.activeBackground"] == c["statusBar.background"] == "#080B10"
    assert c["tab.activeBackground"] == "#161616"
    assert c["editorCursor.foreground"] == c["focusBorder"] == c["button.background"] == "#9AD5F5"
    assert c["editor.selectionBackground"] == "#294352"
    assert c["editor.lineHighlightBackground"] == "#1C2228"
    assert c["editor.findMatchBackground"] == "#382C19"
    assert c["editorIndentGuide.background1"] == "#343E46"
    assert c["editorLineNumber.foreground"] == "#909090"
    assert c["gitDecoration.modifiedResourceForeground"] == "#E09B72"
    assert c["gitDecoration.addedResourceForeground"] == "#B4C795"
    assert c["gitDecoration.deletedResourceForeground"] == c["errorForeground"] == "#E57373"


def test_dark_foreground_on_accent(palette) -> None:
    c = workbench_colors(palette)
    assert c["button.foreground"] == c["badge.foreground"] == "#0D0D0D"


def test_crimson_ice_token_rules(palette) -> None:
    rules = textmate_tokens(palette)
    assert _rule(rules, "Keywords")["settings"]["foreground"] == "#F07178"
    assert _rule(rules, "Functions and methods")["settings"]["foreground"] == "#82CFFF"
    assert _rule(rules, "Strings")["settings"]["foreground"] == "#C3E88D"
    assert _rule(rules, "Numbers")["settings"]["foreground"] == "#FFCB6B"
    assert _rule(rules, "Classes and types")["settings"]["foreground"] == "#89DDFF"
    assert _rule(rules, "Comments")["settings"] == {"foreground": "#808080", "fontStyle": "italic"}
    assert _rule(rules, "Variables")["settings"]["foreground"] == "#E4E4E4"


def test_semantic_tokens_agree_with_textmate(palette) -> None:
    sem, rules = semantic_tokens(palette), textmate_tokens(palette)
    assert sem["class"] == sem["type"] == _rule(rules, "Classes and types")["settings"]["foreground"]
    assert sem["function"] == sem["method"] == _rule(rules, "Functions and methods")["settings"]["foreground"]
    assert sem["keyword"] == _rule(rules, "Keywords")["settings"]["foreground"]
    assert sem["string"] == _rule(rules, "Strings")["settings"]["foreground"]


def test_terminal_is_copper_and_ice(palette) -> None:
    t = terminal_colors(palette)
    assert len([k for k in t if k.startswith("terminal.ansi")]) == 16
    assert t["terminal.ansiRed"] == "#E57373" and t["terminal.ansiBrightWhite"] == "#FFFFFF"
    assert t["terminal.background"] == "#0D0D0D" and t["terminalCursor.foreground"] == "#9AD5F5"


def test_generated_themes_validate(palette) -> None:
    dark = dark_theme(palette)
    assert dark["semanticHighlighting"] is True and dark["type"] == "dark"
    assert validate_color_theme(dark, "dark") == []
    light = light_theme(dark, palette)
    assert light["type"] == "light"
    assert validate_color_theme(light, "light") == []


def test_validator_catches_bad_color(palette) -> None:
    dark = dark_theme(palette)
    dark["colors"]["editor.background"] = "black"
    assert any("editor.background" in p for p in validate_color_theme(dark, "dark"))

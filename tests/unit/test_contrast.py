from noxora_builder.generators.color_theme import dark_theme
from noxora_builder.validators.contrast_validator import contrast_checks, contrast_report


def test_core_syntax_readable_on_editor(palette) -> None:
    checks = {c.name: c for c in contrast_checks(dark_theme(palette))}
    for name in ("Keywords", "Functions and methods", "Strings", "Numbers", "Classes and types", "Variables"):
        assert checks[f"{name} on editor"].passed, name


def test_report_lists_every_check(palette) -> None:
    text, failures = contrast_report(dark_theme(palette))
    assert text.count("\n| ") == len(contrast_checks(dark_theme(palette))) + 1
    assert all(f.ratio < f.target for f in failures)

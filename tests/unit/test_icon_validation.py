from pathlib import Path

from noxora_builder.validators.icon_validator import validate_icon_theme, validate_svg


def write(tmp: Path, name: str, text: str) -> Path:
    p = tmp / name
    p.write_text(text)
    return p


def test_valid_svg(tmp_path: Path) -> None:
    ok = write(
        tmp_path, "ok.svg", '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 16 16"><path d="M0 0h1"/></svg>'
    )
    assert validate_svg(ok) == []


def test_unsafe_svgs_are_flagged(tmp_path: Path) -> None:
    script = write(
        tmp_path, "s.svg", '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1 1"><script>x</script></svg>'
    )
    handler = write(tmp_path, "h.svg", '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1 1" onload="x()"/>')
    external = write(
        tmp_path,
        "e.svg",
        '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1 1"><image href="https://x/y.png"/></svg>',
    )
    broken = write(tmp_path, "b.svg", "<svg")
    assert validate_svg(script) and validate_svg(handler) and validate_svg(external) and validate_svg(broken)


def test_missing_definition_and_asset(tmp_path: Path) -> None:
    theme = {
        "iconDefinitions": {"_file": {"iconPath": "./missing.svg"}},
        "file": "_file",
        "folder": "_file",
        "folderExpanded": "_file",
        "rootFolder": "_file",
        "rootFolderExpanded": "_file",
        "fileExtensions": {"py": "python"},
    }
    problems = validate_icon_theme(theme, tmp_path)
    assert any("'python' has no definition" in p for p in problems)
    assert any("missing asset" in p for p in problems)

import json
import re

import pytest

from noxora_builder.config import Paths, load_palette
from noxora_builder.generators.folder_icons import build_folders

APPROVED = {
    "src": "#7095B5",
    "services": "#7095B5",
    "api": "#80B8C2",
    "tests": "#94B59A",
    "docs": "#E5B567",
    "config": "#8C949E",
    "database": "#529E9A",
    "security": "#C58B62",
    "assets": "#AD98C4",
    "utils": "#8C949E",
    "build": "#BFA070",
    "scripts": "#C5B28D",
    "docker": "#2496ED",
    "kubernetes": "#326CE5",
    "terraform": "#844FBA",
    "github": "#B0B0B0",
}


def fill(svg: str) -> str:
    return re.search(r'<path[^>]*fill="(#[0-9A-F]{6})"', svg).group(1)


def test_every_specialized_folder_has_both_states(repo: Paths, palette) -> None:
    files = build_folders(repo, palette).files
    for slug, color in APPROVED.items():
        assert fill(files[f"folder-{slug}.svg"]) == color
        assert fill(files[f"folder-{slug}-open.svg"]) == color
        assert files[f"folder-{slug}.svg"] != files[f"folder-{slug}-open.svg"]


def test_default_and_root_variants(repo: Paths, palette) -> None:
    files = build_folders(repo, palette).files
    for name in ("folder.svg", "folder-open.svg", "folder-root.svg", "folder-root-open.svg"):
        assert fill(files[name]) == "#C5B28D"
    assert files["folder.svg"] != files["folder-root.svg"]


def test_all_folders_use_24px_viewbox_and_no_background(repo: Paths, palette) -> None:
    for svg in build_folders(repo, palette).files.values():
        assert 'viewBox="0 0 24 24"' in svg
        assert "<rect" not in svg


def test_aliases_follow_spec(repo: Paths, palette) -> None:
    names = build_folders(repo, palette).folder_names
    assert names["src"] == names["sources"] == "_folder_src"
    assert names["endpoints"] == "_folder_api"
    assert names["certs"] == "_folder_security"
    assert names["common"] == "_folder_utils"
    assert names["bin"] == "_folder_scripts"
    assert names["terraform"] == "_folder_terraform"
    assert "infra" not in names  # ambiguous folders must stay default


def test_duplicate_alias_is_rejected(workspace: Paths) -> None:
    file = workspace.mappings / "custom" / "folder-aliases.json"
    data = json.loads(file.read_text())
    data["docs"]["names"].append("src")
    file.write_text(json.dumps(data))
    with pytest.raises(ValueError, match="src"):
        build_folders(workspace, load_palette(workspace))


def test_generation_is_deterministic(repo: Paths, palette) -> None:
    assert build_folders(repo, palette) == build_folders(repo, palette)

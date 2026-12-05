from __future__ import annotations

import shutil
from pathlib import Path

import pytest

from noxora_builder.config import Palette, Paths, default_paths, load_palette

REPO = default_paths()


@pytest.fixture(scope="session")
def repo() -> Paths:
    return REPO


@pytest.fixture(scope="session")
def palette() -> Palette:
    return load_palette(REPO)


@pytest.fixture
def workspace(tmp_path: Path) -> Paths:
    """A scratch copy of the generator inputs, so tests never touch the repository."""
    for name in ("palettes", "templates", "mappings", "upstream"):
        shutil.copytree(REPO.root / name, tmp_path / name)
    for name in ("LICENSE", "THIRD_PARTY_NOTICES.md"):
        shutil.copy(REPO.root / name, tmp_path / name)
    shutil.copytree(REPO.material_icons, tmp_path / "icons" / "material")
    (tmp_path / "themes").mkdir()
    return Paths(tmp_path)

import json
import shutil
import subprocess
from pathlib import Path

import pytest

from noxora_builder.config import Paths
from noxora_builder.validators.package_validator import validate_vsix

pytestmark = pytest.mark.package


@pytest.mark.skipif(shutil.which("npx") is None, reason="Node.js not installed")
def test_vsix_contents(repo: Paths, tmp_path: Path) -> None:
    vsix = tmp_path / "noxora.vsix"
    subprocess.run(
        [shutil.which("npx") or "npx", "--no-install", "vsce", "package", "--out", str(vsix)],
        cwd=repo.root,
        check=True,
        capture_output=True,
    )
    assert validate_vsix(vsix) == []


def test_manifest_registers_both_themes(repo: Paths) -> None:
    pkg = json.loads((repo.root / "package.json").read_text())
    labels = [t["label"] for t in pkg["contributes"]["themes"]]
    assert "Noxora Dark" in labels
    assert pkg["contributes"]["iconThemes"][0]["id"] == "noxora-icons"
    assert "main" not in pkg and "activationEvents" not in pkg
    assert (repo.root / pkg["icon"]).is_file()

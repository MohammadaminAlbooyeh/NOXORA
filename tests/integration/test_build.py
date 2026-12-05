import json

from noxora_builder.config import Paths, load_palette
from noxora_builder.generators.color_theme import generate_color_themes
from noxora_builder.generators.icon_theme import build_icon_theme, write_icon_theme
from noxora_builder.validators.checksum_validator import validate_checksums
from noxora_builder.validators.icon_validator import validate_icon_theme
from noxora_builder.validators.license_validator import validate_licenses


def generate(paths: Paths) -> None:
    palette = load_palette(paths)
    generate_color_themes(paths, palette)
    write_icon_theme(paths, build_icon_theme(paths))


def snapshot(paths: Paths) -> dict[str, bytes]:
    out = {}
    out |= {f.name: f.read_bytes() for f in paths.themes.iterdir()}
    out["icon-theme"] = paths.icon_theme.read_bytes()
    return out


def test_build_is_deterministic(workspace: Paths) -> None:
    generate(workspace)
    first = snapshot(workspace)
    generate(workspace)
    assert snapshot(workspace) == first


def test_committed_outputs_are_up_to_date(repo: Paths, workspace: Paths) -> None:
    generate(workspace)
    assert (workspace.themes / "noxora-dark-color-theme.json").read_bytes() == (
        repo.themes / "noxora-dark-color-theme.json"
    ).read_bytes()
    assert workspace.icon_theme.read_bytes() == repo.icon_theme.read_bytes()


def test_generated_icon_theme_is_complete(workspace: Paths) -> None:
    generate(workspace)
    theme = json.loads(workspace.icon_theme.read_text())
    assert validate_icon_theme(theme, workspace.icons) == []
    assert validate_checksums(workspace) == []
    assert validate_licenses(workspace) == []


def test_representative_associations(repo: Paths) -> None:
    t = json.loads(repo.icon_theme.read_text())
    ext, names, langs = t["fileExtensions"], t["fileNames"], t["languageIds"]
    assert langs["python"] == "python" and langs["javascript"] == "javascript"
    assert langs["typescript"] == "typescript" and langs["rust"] == "rust" and langs["go"] == "go"
    assert langs["java"] == "java" and langs["csharp"] == "csharp" and langs["cpp"] == "cpp"
    assert ext["tsx"] == "react_ts" and langs["vue"] == "vue"
    assert names["dockerfile"] == "docker" and names["package.json"] == "nodejs"
    assert names[".gitignore"] == "git" and langs["markdown"] == "markdown"
    assert ext.get("tf") == "terraform"
    # no over-eager technology guesses
    assert langs.get("sql") != "postgresql" and ext.get("sql") != "postgresql"
    assert langs.get("yaml") != "kubernetes" and ext.get("yaml") != "kubernetes"
    assert t["file"] == "file"


def test_folders_are_original_material(repo: Paths) -> None:
    t = json.loads(repo.icon_theme.read_text())
    defs = t["iconDefinitions"]
    assert (t["folder"], t["folderExpanded"]) == ("folder", "folder-open")
    assert (t["rootFolder"], t["rootFolderExpanded"]) == ("folder-root", "folder-root-open")
    names, expanded = t["folderNames"], t["folderNamesExpanded"]
    assert names["src"] == "folder-src" and expanded["src"] == "folder-src-open"
    assert names["tests"] == "folder-test" and names[".github"] == "folder-github"
    assert names["docker"] == "folder-docker"
    for icon_id in {t["folder"], t["rootFolder"], *names.values(), *expanded.values()}:
        assert defs[icon_id]["iconPath"].startswith("./material/")
    assert not any(k.startswith("_folder") for k in defs)


def test_generation_never_touches_material_assets(workspace: Paths) -> None:
    before = {f.name: f.read_bytes() for f in workspace.material_icons.iterdir()}
    generate(workspace)
    assert {f.name: f.read_bytes() for f in workspace.material_icons.iterdir()} == before

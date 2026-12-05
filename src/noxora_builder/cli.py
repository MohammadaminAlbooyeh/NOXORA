"""Command-line interface: python -m noxora_builder <command>."""

from __future__ import annotations

import argparse
import json
import logging
import shutil
import subprocess
import sys
from pathlib import Path

from noxora_builder.config import Paths, default_paths, load_palette
from noxora_builder.exceptions import NoxoraError, ValidationError
from noxora_builder.generators.color_theme import DARK_FILE, LIGHT_FILE, generate_color_themes
from noxora_builder.generators.folder_icons import build_folders, write_folders
from noxora_builder.generators.icon_theme import build_icon_theme, write_icon_theme
from noxora_builder.importers import material
from noxora_builder.utils.json_utils import read_json, write_json
from noxora_builder.validators.checksum_validator import validate_checksums
from noxora_builder.validators.contrast_validator import contrast_report
from noxora_builder.validators.icon_validator import validate_icon_theme
from noxora_builder.validators.license_validator import validate_licenses
from noxora_builder.validators.package_validator import validate_vsix
from noxora_builder.validators.palette_validator import combined_palette, validate_palette
from noxora_builder.validators.theme_validator import validate_color_theme

log = logging.getLogger("noxora")


# --- commands -----------------------------------------------------------------
def cmd_import_material(paths: Paths, args: argparse.Namespace) -> None:
    lock = material.read_lock(paths)
    data = material.fetch_vsix(lock["version"], args.vsix)
    report = material.import_material(paths, data, lock)
    log.info(
        "imported Material %s: %d icons (%d added, %d removed, %d changed)",
        report["version"],
        report["icons"],
        len(report["added"]),
        len(report["removed"]),
        len(report["changed"]),
    )


def cmd_update_material(paths: Paths, args: argparse.Namespace) -> None:
    data = material.fetch_vsix(args.version, args.vsix)
    lock = material.update_lock(paths, args.version, args.commit, data)
    report = material.import_material(paths, data, lock)
    log.info(
        "updated Material to %s; review upstream/material-icon-theme/import-report.json "
        "(%d added, %d removed, %d changed) and record it in CHANGELOG.md",
        args.version,
        len(report["added"]),
        len(report["removed"]),
        len(report["changed"]),
    )


def cmd_generate_theme(paths: Paths, _: argparse.Namespace) -> None:
    palette = load_palette(paths)
    write_json(paths.palettes / "palette.json", combined_palette(palette))
    written = generate_color_themes(paths, palette)
    log.info("color themes: %s", ", ".join(written) or "up to date")


def cmd_generate_folders(paths: Paths, _: argparse.Namespace) -> None:
    written = write_folders(paths, build_folders(paths, load_palette(paths)))
    log.info("folder icons: %s", f"{len(written)} written" if written else "up to date")


def cmd_generate_icons(paths: Paths, _: argparse.Namespace) -> None:
    folders = build_folders(paths, load_palette(paths))
    write_folders(paths, folders)
    changed = write_icon_theme(paths, build_icon_theme(paths, folders))
    log.info("icon theme: %s", "written" if changed else "up to date")


def cmd_generate(paths: Paths, args: argparse.Namespace) -> None:
    cmd_generate_theme(paths, args)
    cmd_generate_icons(paths, args)


def cmd_validate(paths: Paths, _: argparse.Namespace) -> None:
    palette = load_palette(paths)
    problems = validate_palette(paths, palette)
    for name in (DARK_FILE, LIGHT_FILE):
        problems += validate_color_theme(read_json(paths.themes / name), name)
    problems += validate_icon_theme(read_json(paths.icon_theme), paths.icons)
    problems += validate_checksums(paths)
    problems += validate_licenses(paths)
    if problems:
        raise ValidationError(problems)
    log.info("validation passed")


def cmd_check_contrast(paths: Paths, _: argparse.Namespace) -> None:
    text, failures = contrast_report(read_json(paths.themes / DARK_FILE))
    out = paths.docs / "CONTRAST_REPORT.md"
    out.parent.mkdir(exist_ok=True)
    out.write_text(text, encoding="utf-8")
    log.info("contrast: %d check(s) below target; report written to %s", len(failures), out.relative_to(paths.root))
    for ch in failures:
        log.warning("  %s / %s: %.2f < %g", ch.group, ch.name, ch.ratio, ch.target)


def cmd_build(paths: Paths, args: argparse.Namespace) -> None:
    cmd_generate(paths, args)
    cmd_validate(paths, args)
    cmd_check_contrast(paths, args)


def cmd_package(paths: Paths, args: argparse.Namespace) -> None:
    cmd_build(paths, args)
    version = read_json(paths.root / "package.json")["version"]
    paths.dist.mkdir(exist_ok=True)
    vsix = paths.dist / f"noxora-{version}.vsix"
    npx = shutil.which("npx")
    if npx is None:
        raise NoxoraError("npx not found; install Node.js and run `npm install`")
    subprocess.run([npx, "vsce", "package", "--out", str(vsix)], cwd=paths.root, check=True)
    problems = validate_vsix(vsix)
    if problems:
        raise ValidationError(problems)
    log.info("packaged and inspected %s", vsix.relative_to(paths.root))


def cmd_clean(paths: Paths, _: argparse.Namespace) -> None:
    removed = 0
    for pattern in ("dist/*.vsix", "*.vsix"):
        for f in paths.root.glob(pattern):
            f.unlink()
            removed += 1
    for cache in (".pytest_cache", ".mypy_cache", ".ruff_cache"):
        if (paths.root / cache).exists():
            shutil.rmtree(paths.root / cache)
            removed += 1
    for pycache in (paths.root / "src").rglob("__pycache__"):
        shutil.rmtree(pycache)
    log.info("clean: removed %d artifact(s)", removed)


COMMANDS = {
    "import-material": (cmd_import_material, "Import the pinned Material release (upstream/.../version.lock.json)"),
    "update-material": (cmd_update_material, "Explicitly switch to another Material release and re-import"),
    "generate-theme": (cmd_generate_theme, "Generate the color themes from the palettes"),
    "generate-folders": (cmd_generate_folders, "Generate the custom folder SVGs"),
    "generate-icons": (cmd_generate_icons, "Generate folder SVGs and the complete icon theme"),
    "generate": (cmd_generate, "Generate all theme and icon outputs"),
    "validate": (cmd_validate, "Validate palettes, themes, icons, checksums and licenses"),
    "check-contrast": (cmd_check_contrast, "Write docs/CONTRAST_REPORT.md"),
    "build": (cmd_build, "generate + validate + check-contrast"),
    "package": (cmd_package, "build, then package and inspect dist/noxora-<version>.vsix"),
    "clean": (cmd_clean, "Remove disposable build artifacts and caches"),
}


def parser() -> argparse.ArgumentParser:
    ap = argparse.ArgumentParser(prog="noxora_builder", description="Noxora development build engine.")
    ap.add_argument("-v", "--verbose", action="store_true")
    sub = ap.add_subparsers(dest="command", required=True)
    for name, (_, help_text) in COMMANDS.items():
        sp = sub.add_parser(name, help=help_text, description=help_text)
        if name in ("import-material", "update-material"):
            sp.add_argument("--vsix", type=Path, help="use a local copy of the upstream .vsix instead of downloading")
        if name == "update-material":
            sp.add_argument("--version", required=True, help="Material release version, e.g. 5.41.0")
            sp.add_argument("--commit", required=True, help="git commit of that release tag")
    return ap


def main(argv: list[str] | None = None) -> int:
    args = parser().parse_args(argv)
    logging.basicConfig(level=logging.DEBUG if args.verbose else logging.INFO, format="%(message)s")
    paths = default_paths()
    try:
        COMMANDS[args.command][0](paths, args)
    except ValidationError as exc:
        log.error("%s", exc)
        return 2
    except (NoxoraError, OSError, KeyError, ValueError, json.JSONDecodeError, subprocess.CalledProcessError) as exc:
        log.error("error: %s", exc)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())

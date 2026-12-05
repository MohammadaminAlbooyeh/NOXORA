from __future__ import annotations

from noxora_builder.config import Paths
from noxora_builder.utils.hashing import sha256_file
from noxora_builder.utils.json_utils import read_json

NON_ASSET = {"LICENSE.txt"}


def validate_checksums(paths: Paths) -> list[str]:
    problems: list[str] = []
    expected: dict[str, str] = read_json(paths.upstream / "checksums.json")
    present = {p.name for p in paths.material_icons.glob("*") if p.name not in NON_ASSET}
    for name in sorted(set(expected) - present):
        problems.append(f"material: missing asset {name}")
    for name in sorted(present - set(expected)):
        problems.append(f"material: unrecorded asset {name}")
    for name in sorted(set(expected) & present):
        if sha256_file(paths.material_icons / name) != expected[name]:
            problems.append(f"material: {name} differs from the pinned upstream checksum")
    lock = read_json(paths.upstream / "version.lock.json")
    for key in ("version", "commit", "artifact_sha256"):
        if not lock.get(key) or "SELECTED" in str(lock[key]):
            problems.append(f"upstream lock: '{key}' is not set")
    return problems

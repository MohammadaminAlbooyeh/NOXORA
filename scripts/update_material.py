#!/usr/bin/env python3
"""Thin entry point for: python -m noxora_builder update-material"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "src"))

from noxora_builder.cli import main  # noqa: E402

sys.exit(main(["update-material", *sys.argv[1:]]))

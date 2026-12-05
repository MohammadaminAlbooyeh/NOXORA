PY ?= .venv/bin/python
CLI = $(PY) -m noxora_builder

.PHONY: setup import-material update-material generate validate contrast lint format typecheck test build package clean

setup:            ## Install development dependencies
	uv venv .venv || python3 -m venv .venv
	uv pip install --python $(PY) -e ".[dev]" || $(PY) -m pip install -e ".[dev]"
	npm ci

import-material:  ## Import the pinned Material release
	$(CLI) import-material

update-material:  ## make update-material VERSION=x.y.z COMMIT=<sha>
	$(CLI) update-material --version $(VERSION) --commit $(COMMIT)

generate:         ## Generate theme and icon outputs
	$(CLI) generate

validate:         ## Validate generated artifacts
	$(CLI) validate

contrast:         ## Write docs/CONTRAST_REPORT.md
	$(CLI) check-contrast

lint:
	$(PY) -m ruff check src tests scripts

format:
	$(PY) -m ruff format src tests scripts

typecheck:
	$(PY) -m mypy

test:
	$(PY) -m pytest

build:            ## Generate and validate all outputs
	$(CLI) build

package:          ## Build, package and inspect dist/noxora-<version>.vsix
	$(CLI) package

clean:            ## Remove disposable artifacts only
	$(CLI) clean

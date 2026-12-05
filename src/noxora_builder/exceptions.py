class NoxoraError(Exception):
    """Base error for the build engine."""


class PaletteError(NoxoraError):
    """A palette file is missing, malformed or contains an invalid color."""


class ValidationError(NoxoraError):
    """A generated or imported artifact failed validation."""

    def __init__(self, problems: list[str]) -> None:
        self.problems = problems
        super().__init__(f"{len(problems)} validation problem(s):\n" + "\n".join(f"  - {p}" for p in problems))


class ChecksumError(NoxoraError):
    """An upstream artifact or imported asset does not match its recorded checksum."""

"""Sample FastAPI-style service used to review Noxora syntax colors."""

from __future__ import annotations

import re
from dataclasses import dataclass
from typing import Protocol

TIMEOUT: float = 3.14  # seconds
PORT = 5432
PATTERN = re.compile(r"^user_(\d+)$")


class Database(Protocol):
    def fetch(self, query: str, *params: object) -> list[dict[str, object]]: ...


@dataclass(frozen=True)
class User:
    username: str
    active: bool = True


async def login(db: Database, username: str, password: str | None = None) -> User | None:
    if not username or password is None:
        return None
    rows = db.fetch("SELECT * FROM users WHERE name = %s", username)
    for row in rows:
        try:
            return User(username=str(row["name"]), active=bool(row.get("active", 0x1)))
        except KeyError as exc:
            print(f"missing column: {exc!r}\n")
    return None

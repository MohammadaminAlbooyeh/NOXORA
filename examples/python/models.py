from enum import Enum


class Role(Enum):
    ADMIN = "admin"
    VIEWER = "viewer"


def is_admin(role: Role) -> bool:
    return role is Role.ADMIN

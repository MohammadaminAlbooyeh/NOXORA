import logging

from models import Role, is_admin

log = logging.getLogger(__name__)


@staticmethod
def check(role: Role) -> None:
    log.info("checking %s", role.value)
    assert is_admin(role), "admin required"

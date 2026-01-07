from passlib.context import CryptContext
import secrets

pwd_context = CryptContext(
    schemes=["bcrypt"],
    deprecated="auto"
)
def hash_password(password: str) -> str:
    # bcrypt max length = 72 bytes
    safe_password = password[:72]
    return pwd_context.hash(safe_password)


def verify_password(password: str, hashed: str) -> bool:
    safe_password = password[:72]
    return pwd_context.verify(safe_password, hashed)

def generate_token() -> str:
    return secrets.token_hex(32)

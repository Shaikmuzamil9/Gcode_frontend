
from app.core.security_utils import hash_password
import sys

try:
    print("Testing '123456'...")
    h = hash_password("123456")
    print(f"Success: {h}")
except Exception as e:
    print(f"Error: {e}")
    import traceback
    traceback.print_exc()

try:
    print("\nTesting long password...")
    long_pass = "a" * 100
    h = hash_password(long_pass)
    print(f"Success with long pass: {h}")
except Exception as e:
    print(f"Error with long pass: {e}")

from fastapi import APIRouter, Request
from app.core.db_connection import get_db_connection
from app.core.request_helpers import get_param, require_params
from app.core.security_utils import hash_password

router = APIRouter()

@router.post("/register")
async def register(request: Request):
    try:
        name = await get_param(request, "name")
        email = await get_param(request, "email")
        password = await get_param(request, "password")

        require_params({
            "name": name,
            "email": email,
            "password": password
        })

        conn = get_db_connection()
        cursor = conn.cursor(dictionary=True)

        cursor.execute(
            "SELECT id FROM users WHERE email=%s",
            (email,)
        )
        if cursor.fetchone():
            return {
                "status": "error",
                "message": "Email already exists"
            }

        hashed_password = hash_password(password)

        cursor.execute(
            "INSERT INTO users (name, email, password) VALUES (%s, %s, %s)",
            (name, email, hashed_password)
        )
        user_id = cursor.lastrowid
        conn.close()

        return {
            "status": "success",
            "message": "User registered successfully",
            "data": {
                "user_id": user_id
            }
        }
    except Exception as e:
        print(f"ERROR in /register: {str(e)}")
        import traceback
        traceback.print_exc()
        return {
            "status": "error",
            "message": f"Server Error: {str(e)}"
        }




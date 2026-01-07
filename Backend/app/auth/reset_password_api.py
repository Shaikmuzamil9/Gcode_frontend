from fastapi import APIRouter, Request
from app.core.db_connection import get_db_connection
from app.core.request_helpers import get_param, require_params
from app.core.security_utils import hash_password

router = APIRouter()

@router.post("/reset-password")
async def reset_password(request: Request):
    email = await get_param(request, "email")
    token = await get_param(request, "token")
    new_password = await get_param(request, "new_password")

    require_params({
        "email": email,
        "token": token,
        "new_password": new_password
    })

    conn = get_db_connection()
    cursor = conn.cursor(dictionary=True)

    cursor.execute(
        "SELECT id FROM users WHERE email=%s AND reset_token=%s",
        (email, token)
    )
    user = cursor.fetchone()

    if not user:
        return {
            "status": "error",
            "message": "Invalid or expired token"
        }

    hashed_password = hash_password(new_password)

    cursor.execute(
        "UPDATE users SET password=%s, reset_token=NULL, reset_token_expiry=NULL WHERE id=%s",
        (hashed_password, user["id"])
    )

    return {
        "status": "success",
        "message": "Password reset successfully"
    }

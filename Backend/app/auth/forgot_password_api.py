from fastapi import APIRouter, Request
from app.core.db_connection import get_db_connection
from app.core.request_helpers import get_param, require_params
from app.core.security_utils import generate_token


router = APIRouter()

@router.post("/forgot-password")
async def forgot_password(request: Request):
    email = await get_param(request, "email")

    require_params({
        "email": email
    })

    conn = get_db_connection()
    cursor = conn.cursor(dictionary=True)

    cursor.execute(
        "SELECT id FROM users WHERE email=%s",
        (email,)
    )
    user = cursor.fetchone()

    if not user:
        return {
            "status": "error",
            "message": "Email not found"
        }

    # Generate 6-digit OTP
    import random
    from datetime import datetime, timedelta
    otp = str(random.randint(1000, 9999))
    expiry = datetime.now() + timedelta(minutes=10)

    # Save OTP to DB (reusing reset_token column)
    cursor.execute(
        "UPDATE users SET reset_token=%s, reset_token_expiry=%s WHERE email=%s",
        (otp, expiry, email)
    )
    conn.commit()

    # Send Email
    from app.core.email_utils import send_otp_email
    sent = send_otp_email(email, otp)

    if sent:
        return {
            "status": "success",
            "message": f"OTP sent to your email (Debug: {otp})",
            # "otp": otp # DEBUG ONLY: Remove in production
        }
    else:
        return {
            "status": "error",
            "message": "Failed to send email. Check server logs."
        }

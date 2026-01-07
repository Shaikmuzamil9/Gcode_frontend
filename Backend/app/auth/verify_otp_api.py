from fastapi import APIRouter, Request
from app.core.db_connection import get_db_connection
from app.core.request_helpers import get_param, require_params

router = APIRouter()

@router.post("/verify-otp")
async def verify_otp(request: Request):
    email = await get_param(request, "email")
    otp = await get_param(request, "otp")

    require_params({
        "email": email,
        "otp": otp
    })

    conn = get_db_connection()
    cursor = conn.cursor(dictionary=True)

    # Check if OTP matches and is associated with the email
    from datetime import datetime
    print(f"DEBUG: Verifying OTP for {email} with code {otp}")
    
    cursor.execute(
        "SELECT id, reset_token_expiry, reset_token FROM users WHERE email=%s",
        (email,)
    )
    user_data = cursor.fetchone()
    print(f"DEBUG: DB User Fetch: {user_data}")
    
    # Check if user exists first
    if not user_data:
         print("DEBUG: User not found with that email")
         return {
            "status": "error", 
            "message": "Invalid OTP (User/Email mismatch)"
         }

    # Now check token manually to trace mismatch
    stored_token = user_data.get('reset_token')
    if stored_token != otp:
        print(f"DEBUG: Token Mismatch! Stored: '{stored_token}' vs Received: '{otp}'")
        return {
            "status": "error",
            "message": f"Invalid OTP. Stored: {stored_token}, Received: {otp}"
        }
    
    # Re-running original query for safety or just using the logic above? 
    # Let's stick to the logic we built: check token match explicitly since we fetched by email.
    
    if stored_token == otp:
        user = user_data # Match found
    else:
        user = None # Mismatch

    # cursor.execute(
    #     "SELECT id, reset_token_expiry FROM users WHERE email=%s AND reset_token=%s",
    #     (email, otp)
    # )
    # user = cursor.fetchone()

    if user:
        # Check Expiry
        expiry = user.get("reset_token_expiry")
        if expiry and expiry < datetime.now():
            return {
                "status": "error",
                "message": "OTP Expired"
            }

        # OTP is correct and valid
        return {
            "status": "success",
            "message": "OTP Verified Successfully"
        }
    else:
        return {
            "status": "error",
            "message": "Invalid OTP"
        }

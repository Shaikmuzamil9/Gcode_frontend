
import sys
import os
import mysql.connector
from datetime import datetime, timedelta

# Add parent dir
sys.path.append(os.getcwd())
from app.core.db_connection import get_db_connection

def verify_db_column():
    try:
        conn = get_db_connection()
        cursor = conn.cursor(dictionary=True)
        
        email = "test_expiry@example.com"
        # Ensure test user exists or update existing
        # Let's just update an existing user if possible or insert dummy?
        # Safer to just check column metadata again or try a dummy update on a non-existent user?
        # Update on non-existent won't fail but won't check type.
        
        # Let's check metadata of the column
        cursor.execute("DESCRIBE users reset_token_expiry")
        col_info = cursor.fetchone()
        print(f"Column Info: {col_info}")
        
        if col_info and 'datetime' in str(col_info['Type']).lower():
            print("Column type is verified as DATETIME.")
            return True
        else:
            print("Column type check failed.")
            return False
            
    except Exception as e:
        print(f"Verification Error: {e}")
        return False
    finally:
        if 'conn' in locals() and conn:
            conn.close()

if __name__ == "__main__":
    verify_db_column()

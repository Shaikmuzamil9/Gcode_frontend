
import sys
import os
import mysql.connector

# Add parent dir
sys.path.append(os.getcwd())
try:
    from app.core.db_connection import get_db_connection
except ImportError:
    # Fallback if run from different cwd
    sys.path.append(os.path.dirname(os.getcwd()))
    from app.core.db_connection import get_db_connection

def inspect_users():
    conn = get_db_connection()
    cursor = conn.cursor(dictionary=True)
    
    target_email = "muzzushaik1619@gmail.com"
    print(f"--- LOOKING FOR: {target_email} ---")
    cursor.execute("SELECT id, email, reset_token, reset_token_expiry FROM users WHERE email=%s", (target_email,))
    user = cursor.fetchone()
    
    if user:
        print(f"FOUND USER!")
        print(f"ID: {user['id']}")
        print(f"Email: {user['email']}")
        print(f"Token: {user['reset_token']}")
        print(f"Expiry: {user['reset_token_expiry']}")
    else:
        print("USER NOT FOUND IN DB!")
        
        # Dump all just in case
        print("\n--- ALL USERS ---")
        cursor.execute("SELECT email FROM users")
        for u in cursor.fetchall():
            print(f"- {u['email']}")

    conn.close()

if __name__ == "__main__":
    inspect_users()

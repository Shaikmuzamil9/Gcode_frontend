
import sys
import os

# Ensure the current directory (Backend) is in sys.path
sys.path.append(os.getcwd())

from app.core.db_connection import get_db_connection

def add_column():
    try:
        conn = get_db_connection()
        cursor = conn.cursor()
        
        print("Checking if 'reset_token_expiry' column exists...")
        # Using a safer way to check column that works across mysql versions usually
        cursor.execute("SELECT count(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'reset_token_expiry'")
        result = cursor.fetchone()
        
        if result and result[0] > 0:
            print("Column 'reset_token_expiry' already exists.")
        else:
            print("Adding 'reset_token_expiry' column...")
            cursor.execute("ALTER TABLE users ADD COLUMN reset_token_expiry DATETIME DEFAULT NULL AFTER reset_token")
            # Usually get_db_connection autocommits, but to be sure if using raw cursor
            # The db_connection.py says autocommit=True, so we might be good.
            # But let's check if the logic in db_connection returns a connection object with autocommit
            pass
            
        print("Database schema update completed.")
            
        cursor.close()
        conn.close()
        return True
    except Exception as e:
        print(f"Error: {e}")
        return False

if __name__ == "__main__":
    add_column()

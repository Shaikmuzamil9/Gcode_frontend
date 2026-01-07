from fastapi import APIRouter, File, UploadFile, Form, HTTPException
import os
import uuid
from datetime import datetime
from app.gcode.image_to_gcode_engine import convert_image_to_gcode
from app.core.db_connection import get_db_connection

router = APIRouter()

@router.post("/convert_image_to_gcode")
async def convert_image_to_gcode_endpoint(
    user_id: str = Form(...),
    image: UploadFile = File(...),
    feed_rate: str = Form(...),
    spindle_speed: str = Form(...),
    cut_depth: str = Form(...),
    threshold: str = Form("32"),
    path_type: str = Form("Outline")
):
    """
    Accept an uploaded image and convert it to G-code.
    """
    try:
        # Create uploads directory if it doesn't exist
        uploads_dir = os.path.join("app", "uploads", "images")
        os.makedirs(uploads_dir, exist_ok=True)

        # Generate unique filename
        file_extension = os.path.splitext(image.filename)[1]
        unique_filename = f"{uuid.uuid4()}{file_extension}"
        image_path = os.path.join(uploads_dir, unique_filename)

        # Save uploaded image
        with open(image_path, "wb") as f:
            content = await image.read()
            f.write(content)

        # Convert image to G-code (engine doesn't use other params yet)
        gcode_disk_path = convert_image_to_gcode(image_path)

        # Extract public path
        normalized = gcode_disk_path.replace("\\", "/")
        uploads_index = normalized.find("/uploads/")
        
        if uploads_index == -1:
            raise HTTPException(status_code=500, detail="Invalid gcode path")

        gcode_public_path = normalized[uploads_index:]
        
        # Generate a name for the G-code file
        gcode_filename = os.path.basename(gcode_disk_path)
        gcode_name = f"GCode_{datetime.now().strftime('%Y%m%d_%H%M%S')}"
        
        # Save to database
        try:
            conn = get_db_connection()
            cursor = conn.cursor()
            
            user_id_int = int(user_id)
            
            # First, check if the user exists
            cursor.execute("SELECT id FROM users WHERE id = %s", (user_id_int,))
            user_exists = cursor.fetchone()
            
            if not user_exists:
                if user_id_int == 999:
                    # Automatically create demo user if it doesn't exist
                    print("Creating Demo User (999) in database...")
                    try:
                        cursor.execute(
                            "INSERT INTO users (id, name, email, password) VALUES (999, 'Demo User', 'demo@example.com', 'demo_pass')"
                        )
                        conn.commit()
                        user_exists = True
                        print("Demo User created successfully.")
                    except Exception as e:
                        print(f"Error creating Demo User: {str(e)}")
                
            if not user_exists:
                print(f"Warning: User ID {user_id} does not exist in the database. Cannot save G-code.")
                gcode_id = None
            else:
                insert_query = """
                    INSERT INTO gcodes (user_id, name, gcode_path, created_at)
                    VALUES (%s, %s, %s, NOW())
                """
                cursor.execute(insert_query, (user_id_int, gcode_name, gcode_public_path))
                conn.commit()
                
                gcode_id = cursor.lastrowid
                print(f"G-code saved to database with ID: {gcode_id} for user ID: {user_id_int}")
            
            cursor.close()
            conn.close()
            
        except Exception as db_error:
            import traceback
            print(f"CRITICAL Database error: {str(db_error)}")
            print(traceback.format_exc())
            # Don't fail the request if database save fails
            gcode_id = None

        # Calculate G-code stats
        line_count = 0
        file_size_bytes = os.path.getsize(gcode_disk_path)
        file_size_kb = round(file_size_bytes / 1024, 1)
        
        with open(gcode_disk_path, "r") as f:
            for line in f:
                if line.strip():
                    line_count += 1
        
        # Duration estimate (Heuristic: 3.5s per line / 60)
        # Using the actual feed_rate if it's a number
        try:
            fr = float(feed_rate)
            # Rough estimate: 200mm avg travel per line / feed_rate_mm_min
            duration_mins = round((line_count * 200) / max(fr, 1), 1)
        except:
            duration_mins = round((line_count * 3.5) / 60, 1)

        return {
            "status": "success",
            "message": "G-code generated successfully" + (" (Saved to DB)" if gcode_id else " (Not saved to DB)"),
            "gcode_path": gcode_public_path,
            "gcode_url": f"http://10.37.15.100:5000{gcode_public_path}",
            "gcode_id": gcode_id,
            "line_count": line_count,
            "file_size_kb": file_size_kb,
            "duration_mins": duration_mins
        }

    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Error generating G-code: {str(e)}")

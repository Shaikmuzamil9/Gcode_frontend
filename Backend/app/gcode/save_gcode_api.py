from fastapi import APIRouter, Request
from app.core.db_connection import get_db_connection
from app.core.request_helpers import get_param, require_params

router = APIRouter()

@router.post("/save")
async def save_gcode(request: Request):
    user_id = await get_param(request, "user_id")
    name = await get_param(request, "name")
    gcode_path = await get_param(request, "gcode_path")

    require_params({
        "user_id": user_id,
        "name": name,
        "gcode_path": gcode_path
    })

    conn = get_db_connection()
    cursor = conn.cursor()

    try:
        cursor.execute(
            """
            INSERT INTO gcodes (user_id, name, gcode_path, created_at)
            VALUES (%s, %s, %s, NOW())
            """,
            (user_id, name, gcode_path)
        )
        conn.commit()
        gcode_id = cursor.lastrowid
        
        return {
            "status": "success",
            "message": "G-code saved successfully",
            "gcode_id": gcode_id
        }
    except Exception as e:
        print(f"Error saving G-code: {str(e)}")
        return {
            "status": "error",
            "message": f"Failed to save G-code: {str(e)}"
        }
    finally:
        cursor.close()
        conn.close()

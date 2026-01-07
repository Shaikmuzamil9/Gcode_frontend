import os
import uuid
import cv2
import numpy as np

# ---------------- GCODE GENERATION (VECTOR ONLY) ----------------

class GCodeWriter:
    def __init__(self, feed_rate=1200, safe_z=5.0, cut_z=-1.0):
        self.feed_rate = feed_rate
        self.safe_z = safe_z
        self.cut_z = cut_z
        self.gcode = []
        
        # STEP 5: Include required headers
        self.gcode.append("G21 ; Millimeters")
        self.gcode.append("G90 ; Absolute positioning")
        self.gcode.append(f"G0 Z{self.safe_z}")

    def add_vector_path(self, path):
        """STEP 5: One contour = one toolpath"""
        if len(path) < 2: return
        
        # Move to contour start (Tool up)
        start_x, start_y = path[0]
        self.gcode.append(f"G0 X{start_x:.3f} Y{start_y:.3f}")
        
        # Tool down
        self.gcode.append(f"G1 Z{self.cut_z} F300")
        
        # Follow contour (Continuous G1 moves)
        for i in range(1, len(path)):
            x, y = path[i]
            self.gcode.append(f"G1 X{x:.3f} Y{y:.3f} F{self.feed_rate}")
            
        # Tool up
        self.gcode.append(f"G0 Z{self.safe_z}")

    def get_gcode(self):
        # Footer
        self.gcode.append("G0 X0 Y0")
        self.gcode.append("M30")
        return "\n".join(self.gcode)

# ---------------- PIPELINE STEPS 1-4 ----------------

# =================================================================
# FINAL VECTOR PIPELINE (PURE CONTOUR TRACING - NO RASTER)
# =================================================================

def process_image_to_vectors(image_path):
    """
    STRICT VECTOR LOGIC: Converts image to continuous geometric paths.
    NO ROW-BY-ROW OR SCANLINE LOGIC ALLOWED.
    """
    img = cv2.imread(image_path)
    if img is None: return []
    
    # 1. Grayscale
    gray = cv2.cvtColor(img, cv2.COLOR_BGR2GRAY)
    
    # 2. SOURCE-AGNOSTIC NORMALIZATION
    # GaussianBlur to suppress sensor noise
    gray = cv2.GaussianBlur(gray, (5,5), 0)
    # Histogram equalization for contrast consistency
    gray = cv2.equalizeHist(gray)
    
    # 3. EDGE DETECTION (NO SHADING)
    # Strict thresholds to capture outlines only
    edges = cv2.Canny(gray, 80, 160)
    
    # Clean up edges
    kernel = np.ones((3,3), np.uint8)
    edges = cv2.morphologyEx(edges, cv2.MORPH_CLOSE, kernel)
    
    # 4. CONTOUR EXTRACTION (CORE VECTOR FIX)
    # RETR_EXTERNAL = High-level outlines only. No fills/scanlines.
    # CHAIN_APPROX_NONE = Preserve all geometric detail.
    contours, _ = cv2.findContours(
        edges, 
        cv2.RETR_EXTERNAL, 
        cv2.CHAIN_APPROX_NONE
    )
    
    # 5. PATH CLEANUP & SMOOTHING
    def simplify(cnt, epsilon=1.5):
        return cv2.approxPolyDP(cnt, epsilon, True)

    # Discard tiny noise points (Min length 30 as requested)
    clean_contours = [simplify(c) for c in contours if len(c) > 30]
    
    if not clean_contours:
        return []

    # 6. AUTO-CROP & CENTERING LOGIC
    # Find bounding box of all geometric paths
    all_pts = []
    for cnt in clean_contours:
        for pt in cnt: all_pts.append(pt[0])
    
    pts_arr = np.array(all_pts)
    min_x, min_y = np.min(pts_arr, axis=0)
    max_x, max_y = np.max(pts_arr, axis=0)
    
    bbox_w = max_x - min_x
    bbox_h = max_y - min_y
    # Fit into 190mm space (5mm margins on each side)
    fit_scale = 190.0 / max(bbox_w, bbox_h, 1)
    
    vector_paths = []
    for cnt in clean_contours:
        path = []
        for pt in cnt:
            x, y = pt[0]
            # Transform: Center, Scale, and Flip Y for CNC space
            nx = (x - min_x) * fit_scale + 5
            ny = (y - min_y) * fit_scale + 5
            ny_cnc = 200 - ny # Image Y=0 -> CNC Y=200
            path.append((float(nx), float(ny_cnc)))
        vector_paths.append(path)
            
    return vector_paths


def convert_image_to_gcode(image_path: str) -> str:
    """
    GENERATES VECTOR G-CODE FROM GEOMETRIC CURVES.
    NO ROW-SCANNING logic exists here.
    """
    # Get continuous geometric paths
    paths = process_image_to_vectors(image_path)
    if not paths:
        raise ValueError("No valid vector paths found. Try a clearer image.")

    SAFE_Z = 5.0
    CUT_Z = -1.0
    FEED_RATE = 1200
    
    gcode = []
    # Headers
    gcode.append("G21 ; Millimeters")
    gcode.append("G90 ; Absolute positioning")

    # ONE CONTOUR = ONE CONTINUOUS TOOLPATH
    for path in paths:
        if not path: continue
        
        start_pt = path[0]
        
        # 1. TOOL UP, MOVE TO START
        gcode.append(f"G0 Z{SAFE_Z}")
        gcode.append(f"G0 X{start_pt[0]:.3f} Y{start_pt[1]:.3f}")
        
        # 2. TOOL DOWN
        gcode.append(f"G1 Z{CUT_Z} F300")
        
        # 3. FOLLOW GEOMETRIC CURVE (X and Y change together!)
        for pt in path:
            gcode.append(f"G1 X{pt[0]:.3f} Y{pt[1]:.3f} F{FEED_RATE}")
            
        # 4. TOOL UP
        gcode.append(f"G0 Z{SAFE_Z}")

    # Footer
    gcode.append("G0 X0 Y0")
    gcode.append("M30")
    
    gcode_content = "\n".join(gcode)

    # Save logic
    gcode_dir = os.path.join(os.path.dirname(image_path), "..", "gcodes")
    os.makedirs(gcode_dir, exist_ok=True)
    gcode_filename = f"{uuid.uuid4()}.gcode"
    gcode_path = os.path.join(gcode_dir, gcode_filename)

    with open(gcode_path, "w") as f:
        f.write(gcode_content)

    return gcode_path




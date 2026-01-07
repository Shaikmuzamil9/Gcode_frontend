package com.simats.gcode.gcode;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

public class VoxelPreviewView extends View {
    private GCodeParser.ParseResult parseResult;
    private Paint sidePaint;
    private Paint topPaint;
    private Paint travelPaint;
    private Paint backgroundPaint;
    private android.graphics.Bitmap cachedBitmap;
    
    private float currentZoom = 1.0f;
    private float translateX = 0f;
    private float translateY = 0f;
    
    private ScaleGestureDetector scaleGestureDetector;
    private float lastTouchX;
    private float lastTouchY;

    public VoxelPreviewView(Context context) {
        super(context);
        init(context);
    }

    public VoxelPreviewView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        // "Perfect Tree" 3D Theme: Monochrome extrusion on white background
        sidePaint = new Paint();
        sidePaint.setColor(Color.parseColor("#E0E0E0")); // Light grey depth
        sidePaint.setStyle(Paint.Style.FILL);
        sidePaint.setAntiAlias(true);

        topPaint = new Paint();
        topPaint.setColor(Color.parseColor("#1A1A1A")); // Sharp black surface
        topPaint.setStyle(Paint.Style.STROKE);
        topPaint.setStrokeWidth(2.5f);
        topPaint.setAntiAlias(true);
        topPaint.setStrokeCap(Paint.Cap.ROUND);
        topPaint.setStrokeJoin(Paint.Join.ROUND);

        travelPaint = new Paint();
        travelPaint.setColor(Color.parseColor("#08000000")); // Near-invisible travel
        travelPaint.setStyle(Paint.Style.STROKE);
        travelPaint.setStrokeWidth(0.5f);

        backgroundPaint = new Paint();
        backgroundPaint.setColor(Color.WHITE);
        backgroundPaint.setStyle(Paint.Style.FILL);

        scaleGestureDetector = new ScaleGestureDetector(context, new ScaleListener());
    }




    public void setParseResult(GCodeParser.ParseResult result) {
        this.parseResult = result;
        resetView();
    }

    public void zoom(float factor) {
        currentZoom *= factor;
        currentZoom = Math.max(0.1f, Math.min(20f, currentZoom));
        cachedBitmap = null;
        invalidate();
    }

    public void resetView() {
        this.currentZoom = 1.0f;
        this.translateX = 0f;
        this.translateY = 0f;
        this.cachedBitmap = null;
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        scaleGestureDetector.onTouchEvent(event);

        if (!scaleGestureDetector.isInProgress()) {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    lastTouchX = event.getX();
                    lastTouchY = event.getY();
                    break;
                case MotionEvent.ACTION_MOVE:
                    float dx = event.getX() - lastTouchX;
                    float dy = event.getY() - lastTouchY;
                    translateX += dx;
                    translateY += dy;
                    lastTouchX = event.getX();
                    lastTouchY = event.getY();
                    cachedBitmap = null;
                    invalidate();
                    break;
            }
        }
        return true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (parseResult == null || parseResult.paths.isEmpty()) return;

        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        // STEP 7: Proper 3D Preview Rendering
        canvas.drawRect(0, 0, w, h, backgroundPaint);

        canvas.save();

        // Isometric Constants
        float cos30 = 0.866f;
        float sin30 = 0.5f;

        // Calculate Bounds in ISO space for centering
        float minIsoX = Float.MAX_VALUE, maxIsoX = Float.MIN_VALUE;
        float minIsoY = Float.MAX_VALUE, maxIsoY = Float.MIN_VALUE;
        
        for (GCodeParser.GPath path : parseResult.paths) {
            for (GCodeParser.GPoint p : path.points) {
                float isoX = (p.x - p.y) * cos30;
                float isoY = (p.x + p.y) * sin30;
                minIsoX = Math.min(minIsoX, isoX);
                maxIsoX = Math.max(maxIsoX, isoX);
                minIsoY = Math.min(minIsoY, isoY);
                maxIsoY = Math.max(maxIsoY, isoY);
            }
        }
        
        float isoWidth = maxIsoX - minIsoX;
        float isoHeight = maxIsoY - minIsoY;
        
        // Fit to screen
        float scaleX = (w * 0.8f) / Math.max(isoWidth, 1);
        float scaleY = (h * 0.6f) / Math.max(isoHeight, 1);
        float baseScale = Math.min(scaleX, scaleY);
        
        float initialOffsetX = w / 2f - (minIsoX + maxIsoX) / 2f * baseScale;
        float initialOffsetY = h * 0.45f - (minIsoY + maxIsoY) / 2f * baseScale;

        // Apply Transformations
        canvas.translate(translateX, translateY);
        canvas.translate(initialOffsetX, initialOffsetY);
        canvas.scale(currentZoom, currentZoom, (w/2f - translateX - initialOffsetX), (h/2f - translateY - initialOffsetY));
        canvas.scale(baseScale, baseScale);

        float extrusionHeight = 16.0f / (baseScale * currentZoom); // Screen-fixed height

        for (GCodeParser.GPath gPath : parseResult.paths) {
            if (gPath.points.size() < 2 || !gPath.isCutting) continue;

            // 1. Side Face (Relief extrusion) - creates the depth effect
            Path sidePath = new Path();
            boolean first = true;
            for (GCodeParser.GPoint p : gPath.points) {
                float isoX = (p.x - p.y) * cos30;
                float isoY = (p.x + p.y) * sin30;
                if (first) { sidePath.moveTo(isoX, isoY); first = false; }
                else sidePath.lineTo(isoX, isoY);
            }
            for (int i = gPath.points.size() - 1; i >= 0; i--) {
                GCodeParser.GPoint p = gPath.points.get(i);
                float isoX = (p.x - p.y) * cos30;
                float isoY = (p.x + p.y) * sin30 + extrusionHeight;
                sidePath.lineTo(isoX, isoY);
            }
            sidePath.close();
            canvas.drawPath(sidePath, sidePaint);

            // 2. Top Face (The vector path itself)
            Path topPath = new Path();
            first = true;
            for (GCodeParser.GPoint p : gPath.points) {
                float isoX = (p.x - p.y) * cos30;
                float isoY = (p.x + p.y) * sin30;
                if (first) { topPath.moveTo(isoX, isoY); first = false; }
                else topPath.lineTo(isoX, isoY);
            }
            
            topPaint.setStrokeWidth(2.5f / (baseScale * currentZoom));
            topPaint.setStrokeCap(Paint.Cap.ROUND);
            topPaint.setStrokeJoin(Paint.Join.ROUND);
            canvas.drawPath(topPath, topPaint);
        }



        
        canvas.restore();
    }


    private class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScale(ScaleGestureDetector detector) {
            float scaleFactor = detector.getScaleFactor();
            currentZoom *= scaleFactor;
            currentZoom = Math.max(0.1f, Math.min(20f, currentZoom));
            float focusX = detector.getFocusX();
            float focusY = detector.getFocusY();
            translateX = focusX - (focusX - translateX) * scaleFactor;
            translateY = focusY - (focusY - translateY) * scaleFactor;
            cachedBitmap = null;
            invalidate();
            return true;
        }
    }
}

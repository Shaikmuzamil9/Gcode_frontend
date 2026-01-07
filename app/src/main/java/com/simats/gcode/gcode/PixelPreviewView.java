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

public class PixelPreviewView extends View {
    private GCodeParser.ParseResult parseResult;
    private Paint cuttingPaint;
    private Paint travelPaint;
    private Paint backgroundPaint;
    private android.graphics.Bitmap cachedBitmap;
    
    private float currentZoom = 1.0f;
    private float translateX = 0f;
    private float translateY = 0f;
    
    private ScaleGestureDetector scaleGestureDetector;
    private float lastTouchX;
    private float lastTouchY;

    public PixelPreviewView(Context context) {
        super(context);
        init(context);
    }

    public PixelPreviewView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        // "Perfect Tree" Theme: High-contrast black paths on white background
        cuttingPaint = new Paint();
        cuttingPaint.setColor(Color.parseColor("#1A1A1A")); // Sharp carbon black
        cuttingPaint.setStyle(Paint.Style.STROKE);
        cuttingPaint.setStrokeWidth(2.0f);
        cuttingPaint.setAntiAlias(true);
        cuttingPaint.setStrokeCap(Paint.Cap.ROUND);
        cuttingPaint.setStrokeJoin(Paint.Join.ROUND);

        travelPaint = new Paint();
        travelPaint.setColor(Color.parseColor("#15000000")); // Very subtle travel
        travelPaint.setStyle(Paint.Style.STROKE);
        travelPaint.setStrokeWidth(0.8f);
        travelPaint.setAntiAlias(true);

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

        // STEP 6: Clean 2D Preview Rendering
        canvas.drawRect(0, 0, w, h, backgroundPaint);

        canvas.save();
        
        // Calculate initial scaling to fit the screen
        float scaleX = (float) w / Math.max(parseResult.width, 1);
        float scaleY = (float) h / Math.max(parseResult.height, 1);
        float baseScale = Math.min(scaleX, scaleY) * 0.9f;
        
        // Centering offset
        float initialOffsetX = (w - (parseResult.width * baseScale)) / 2;
        float initialOffsetY = (h - (parseResult.height * baseScale)) / 2;

        // Apply transformations: Center -> Scale -> Translate (Pan/Zoom)
        canvas.translate(translateX, translateY);
        canvas.translate(initialOffsetX, initialOffsetY);
        canvas.scale(currentZoom, currentZoom, (w/2f - translateX - initialOffsetX), (h/2f - translateY - initialOffsetY));
        canvas.scale(baseScale, baseScale);

        // Compensate stroke width to keep it constant on screen (Professional 2.5px look)
        float displayStrokeWidth = 2.5f; 
        cuttingPaint.setStrokeWidth(displayStrokeWidth / (baseScale * currentZoom));
        // Round caps and joins for "neat" hand-drawn look
        cuttingPaint.setStrokeCap(Paint.Cap.ROUND);
        cuttingPaint.setStrokeJoin(Paint.Join.ROUND);
        
        travelPaint.setStrokeWidth(0.8f / (baseScale * currentZoom));

        for (GCodeParser.GPath gPath : parseResult.paths) {
            if (gPath.points.size() < 2) continue;
            
            Path drawPath = new Path();
            boolean first = true;
            
            for (GCodeParser.GPoint p : gPath.points) {
                if (first) {
                    drawPath.moveTo(p.x, p.y);
                    first = false;
                } else {
                    drawPath.lineTo(p.x, p.y);
                }
            }
            
            canvas.drawPath(drawPath, gPath.isCutting ? cuttingPaint : travelPaint);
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

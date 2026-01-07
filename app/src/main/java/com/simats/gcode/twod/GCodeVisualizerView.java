package com.simats.gcode.twod;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GCodeVisualizerView extends View {

    private Paint toolpathPaint;
    private Paint gridPaint;
    private Paint backgroundPaint;
    private Path toolpath;
    private List<GCodeCommand> commands;
    
    private float currentX = 0;
    private float currentY = 0;
    private float minX = Float.MAX_VALUE;
    private float maxX = Float.MIN_VALUE;
    private float minY = Float.MAX_VALUE;
    private float maxY = Float.MIN_VALUE;
    
    private float scaleFactor = 1.0f;
    private float translateX = 0;
    private float translateY = 0;
    
    private ScaleGestureDetector scaleDetector;
    private GestureDetector gestureDetector;
    
    private boolean showToolpath = true;
    private boolean showGrid = true;
    private boolean showDimensions = false;

    public GCodeVisualizerView(Context context) {
        super(context);
        init();
    }

    public GCodeVisualizerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        toolpathPaint = new Paint();
        toolpathPaint.setColor(Color.parseColor("#4CAF50"));
        toolpathPaint.setStyle(Paint.Style.STROKE);
        toolpathPaint.setStrokeWidth(3);
        toolpathPaint.setAntiAlias(true);

        gridPaint = new Paint();
        gridPaint.setColor(Color.parseColor("#E0E0E0"));
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(1);
        gridPaint.setAntiAlias(true);

        backgroundPaint = new Paint();
        backgroundPaint.setColor(Color.parseColor("#F5F5F5"));
        backgroundPaint.setStyle(Paint.Style.FILL);

        toolpath = new Path();
        commands = new ArrayList<>();
        
        scaleDetector = new ScaleGestureDetector(getContext(), new ScaleListener());
        gestureDetector = new GestureDetector(getContext(), new GestureListener());
    }

    public void setGCode(String gcode) {
        commands.clear();
        parseGCode(gcode);
        buildToolpath();
        invalidate();
    }

    public void setDisplayOptions(boolean showToolpath, boolean showGrid, boolean showDimensions) {
        this.showToolpath = showToolpath;
        this.showGrid = showGrid;
        this.showDimensions = showDimensions;
        invalidate();
    }

    public void zoomIn() {
        scaleFactor *= 1.2f;
        invalidate();
    }

    public void zoomOut() {
        scaleFactor /= 1.2f;
        invalidate();
    }

    public void resetZoom() {
        scaleFactor = 1.0f;
        translateX = 0;
        translateY = 0;
        invalidate();
    }

    private void parseGCode(String gcode) {
        if (gcode == null || gcode.isEmpty()) return;

        String[] lines = gcode.split("\\n");
        Pattern pattern = Pattern.compile("([GXY])([\\d\\.\\-]+)");

        for (String line : lines) {
            line = line.trim().toUpperCase();
            if (line.startsWith("G0") || line.startsWith("G1")) {
                GCodeCommand cmd = new GCodeCommand();
                cmd.isRapid = line.startsWith("G0");
                
                Matcher matcher = pattern.matcher(line);
                while (matcher.find()) {
                    String axis = matcher.group(1);
                    float value = Float.parseFloat(matcher.group(2));
                    
                    if ("X".equals(axis)) cmd.x = value;
                    else if ("Y".equals(axis)) cmd.y = value;
                }
                
                commands.add(cmd);
            }
        }
    }

    private void buildToolpath() {
        toolpath.reset();
        currentX = 0;
        currentY = 0;
        minX = Float.MAX_VALUE;
        maxX = Float.MIN_VALUE;
        minY = Float.MAX_VALUE;
        maxY = Float.MIN_VALUE;
        
        boolean firstMove = true;

        for (GCodeCommand cmd : commands) {
            float x = cmd.x != null ? cmd.x : currentX;
            float y = cmd.y != null ? cmd.y : currentY;

            // Update bounds
            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);

            if (firstMove) {
                toolpath.moveTo(x, y);
                firstMove = false;
            } else {
                if (!cmd.isRapid) {
                    toolpath.lineTo(x, y);
                } else {
                    toolpath.moveTo(x, y);
                }
            }

            currentX = x;
            currentY = y;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Draw background
        canvas.drawRect(0, 0, getWidth(), getHeight(), backgroundPaint);

        canvas.save();

        // Center and scale the toolpath
        float width = maxX - minX;
        float height = maxY - minY;
        
        if (width == 0 || height == 0) return;

        float scaleX = (getWidth() * 0.8f) / width;
        float scaleY = (getHeight() * 0.8f) / height;
        float baseScale = Math.min(scaleX, scaleY);

        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float pathCenterX = (minX + maxX) / 2f;
        float pathCenterY = (minY + maxY) / 2f;

        canvas.translate(centerX + translateX, centerY + translateY);
        canvas.scale(baseScale * scaleFactor, -baseScale * scaleFactor); // Flip Y axis
        canvas.translate(-pathCenterX, -pathCenterY);

        // Draw grid
        if (showGrid) {
            drawGrid(canvas, width, height);
        }

        // Draw toolpath
        if (showToolpath) {
            canvas.drawPath(toolpath, toolpathPaint);
        }

        canvas.restore();
    }

    private void drawGrid(Canvas canvas, float width, float height) {
        float gridSize = 10; // 10mm grid
        
        for (float x = minX; x <= maxX; x += gridSize) {
            canvas.drawLine(x, minY, x, maxY, gridPaint);
        }
        
        for (float y = minY; y <= maxY; y += gridSize) {
            canvas.drawLine(minX, y, maxX, y, gridPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        scaleDetector.onTouchEvent(event);
        gestureDetector.onTouchEvent(event);
        return true;
    }

    private class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScale(ScaleGestureDetector detector) {
            scaleFactor *= detector.getScaleFactor();
            scaleFactor = Math.max(0.1f, Math.min(scaleFactor, 10.0f));
            invalidate();
            return true;
        }
    }

    private class GestureListener extends GestureDetector.SimpleOnGestureListener {
        @Override
        public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
            translateX -= distanceX;
            translateY -= distanceY;
            invalidate();
            return true;
        }
    }

    private static class GCodeCommand {
        Float x;
        Float y;
        boolean isRapid;
    }
}

package com.simats.gcode.gcode;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GCodeParser {

    public static class GPoint {
        public float x, y, z;
        public GPoint(float x, float y, float z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
    
    public static class GPath {
        public List<GPoint> points = new ArrayList<>();
        public boolean isCutting = false;
    }

    public static class ParseResult {
        public List<GPath> paths = new ArrayList<>();
        public float minX = Float.MAX_VALUE;
        public float maxX = Float.MIN_VALUE;
        public float minY = Float.MAX_VALUE;
        public float maxY = Float.MIN_VALUE;
        public int width, height;
    }

    public static ParseResult parse(String gcode) {
        ParseResult result = new ParseResult();
        if (gcode == null || gcode.isEmpty()) return result;

        String[] lines = gcode.split("\\n");
        Pattern xPattern = Pattern.compile("X([\\d\\.\\-]+)");
        Pattern yPattern = Pattern.compile("Y([\\d\\.\\-]+)");
        Pattern zPattern = Pattern.compile("Z([\\d\\.\\-]+)");

        float currentX = 0;
        float currentY = 0;
        float currentZ = 0;
        
        GPath currentPath = new GPath();

        for (String line : lines) {
            line = line.trim().toUpperCase();
            if (line.isEmpty() || line.startsWith(";")) continue;

            boolean isG0 = line.startsWith("G0");
            boolean isG1 = line.startsWith("G1");

            if (isG0 || isG1) {
                Matcher xMatcher = xPattern.matcher(line);
                Matcher yMatcher = yPattern.matcher(line);
                Matcher zMatcher = zPattern.matcher(line);

                if (xMatcher.find()) currentX = Float.parseFloat(xMatcher.group(1));
                if (yMatcher.find()) currentY = Float.parseFloat(yMatcher.group(1));
                if (zMatcher.find()) currentZ = Float.parseFloat(zMatcher.group(1));

                // Path segment logic: New path on every G0 or when Z moves down
                if (isG0) {
                    if (!currentPath.points.isEmpty()) result.paths.add(currentPath);
                    currentPath = new GPath();
                    currentPath.isCutting = false;
                } else if (isG1 && (currentZ < 0)) { // Tool is DOWN
                    if (!currentPath.isCutting && !currentPath.points.isEmpty()) {
                        result.paths.add(currentPath);
                        currentPath = new GPath();
                    }
                    currentPath.isCutting = true;
                } else if (isG1 && (currentZ >= 0)) { // Tool is UP
                    if (currentPath.isCutting && !currentPath.points.isEmpty()) {
                        result.paths.add(currentPath);
                        currentPath = new GPath();
                    }
                    currentPath.isCutting = false;
                }

                currentPath.points.add(new GPoint(currentX, currentY, currentZ));
                
                // Track bounds
                result.minX = Math.min(result.minX, currentX);
                result.maxX = Math.max(result.maxX, currentX);
                result.minY = Math.min(result.minY, currentY);
                result.maxY = Math.max(result.maxY, currentY);
            }
        }
        
        if (!currentPath.points.isEmpty()) result.paths.add(currentPath);

        if (!result.paths.isEmpty()) {
            result.width = (int) (result.maxX - result.minX + 1);
            result.height = (int) (result.maxY - result.minY + 1);

            // Normalize points: Maintain CNC orientation but center for screen
            // Standardizing: Y=0 is bottom in CNC, but Canvas Y=0 is Top.
            // We use the Parser's result.height to flip correctly.
            for (GPath path : result.paths) {
                for (GPoint p : path.points) {
                    p.x -= result.minX;
                    p.y = result.height - (p.y - result.minY);
                }
            }
        }


        return result;
    }
}

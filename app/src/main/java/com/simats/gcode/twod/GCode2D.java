package com.simats.gcode.twod;

import android.graphics.Bitmap;
import android.graphics.Color;
import com.simats.gcode.R;

public class GCode2D {

    /**
     * Converts a Bitmap image to 2D G-code using a more efficient edge-tracing algorithm.
     *
     * @param bitmap The input image.
     * @param scale The scale of the output G-code (e.g., in mm per pixel).
     * @return A string containing the generated G-code.
     */
    public static String generateGCode(Bitmap bitmap, double scale) {
        StringBuilder gcode = new StringBuilder();
        
        // Initial G-code commands
        gcode.append("G90\n"); // Absolute positioning
        gcode.append("G21\n"); // Metric units
        gcode.append("G1 F1000\n"); // Set feed rate

        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        boolean[][] visited = new boolean[height][width];

        // Edge-tracing algorithm
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (!visited[y][x] && isEdge(bitmap, x, y)) {
                    traceEdge(gcode, bitmap, visited, x, y, scale);
                }
            }
        }

        gcode.append("M2\n"); // End of program

        return gcode.toString();
    }

    private static boolean isEdge(Bitmap bitmap, int x, int y) {
        int pixel = bitmap.getPixel(x, y);
        int gray = (Color.red(pixel) + Color.green(pixel) + Color.blue(pixel)) / 3;

        if (gray >= 128) return false; // Not a dark pixel

        // Check neighboring pixels
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int nx = x + dx;
                int ny = y + dy;

                if (nx >= 0 && nx < bitmap.getWidth() && ny >= 0 && ny < bitmap.getHeight()) {
                    int neighborPixel = bitmap.getPixel(nx, ny);
                    int neighborGray = (Color.red(neighborPixel) + Color.green(neighborPixel) + Color.blue(neighborPixel)) / 3;
                    if (neighborGray >= 128) return true; // It's an edge if it has a light neighbor
                }
            }
        }
        return false;
    }

    private static void traceEdge(StringBuilder gcode, Bitmap bitmap, boolean[][] visited, int startX, int startY, double scale) {
        int x = startX;
        int y = startY;

        gcode.append(String.format("G0 X%.2f Y%.2f\n", x * scale, (bitmap.getHeight() - 1 - y) * scale));
        gcode.append("G1 Z-1\n"); // Lower the tool to start cutting

        while (true) {
            visited[y][x] = true;
            gcode.append(String.format("G1 X%.2f Y%.2f\n", x * scale, (bitmap.getHeight() - 1 - y) * scale));

            int nextX = -1, nextY = -1;

            // Find the next unvisited edge pixel
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    if (dx == 0 && dy == 0) continue;

                    int nx = x + dx;
                    int ny = y + dy;

                    if (nx >= 0 && nx < bitmap.getWidth() && ny >= 0 && ny < bitmap.getHeight() && !visited[ny][nx] && isEdge(bitmap, nx, ny)) {
                        nextX = nx;
                        nextY = ny;
                        break;
                    }
                }
                if (nextX != -1) break;
            }

            if (nextX != -1) {
                x = nextX;
                y = nextY;
            } else {
                break; // No more connected edge pixels
            }
        }

        gcode.append("G0 Z0\n"); // Retract the tool
    }
}

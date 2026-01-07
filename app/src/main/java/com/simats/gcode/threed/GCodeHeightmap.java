package com.simats.gcode.threed;

import android.graphics.Bitmap;
import android.graphics.Color;
import com.simats.gcode.R;

public class GCodeHeightmap {

    /**
     * Converts a Bitmap image to 3D heightmap G-code.
     *
     * @param bitmap The input image.
     * @param scale The scale of the output G-code (e.g., in mm per pixel).
     * @param maxDepth The maximum cutting depth (in mm).
     * @return A string containing the generated G-code.
     */
    public static String generateGCode(Bitmap bitmap, double scale, double maxDepth) {
        StringBuilder gcode = new StringBuilder();
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        // Initial G-code commands
        gcode.append("G90\n"); // Absolute positioning
        gcode.append("G21\n"); // Metric units
        gcode.append("G1 F1000\n"); // Set feed rate

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = bitmap.getPixel(x, y);
                int gray = (Color.red(pixel) + Color.green(pixel) + Color.blue(pixel)) / 3;
                double depth = (1.0 - (gray / 255.0)) * maxDepth;

                // Move to the XY position
                gcode.append(String.format("G0 X%.2f Y%.2f\n", x * scale, (height - 1 - y) * scale));
                // Cut to the calculated depth
                gcode.append(String.format("G1 Z-%.2f\n", depth));
            }
            gcode.append("\n"); // Newline for every row for readability
        }

        gcode.append("G0 Z0\n"); // Retract the tool fully at the end
        gcode.append("M2\n"); // End of program

        return gcode.toString();
    }
}

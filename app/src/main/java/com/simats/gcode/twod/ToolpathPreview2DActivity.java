package com.simats.gcode.twod;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import com.simats.gcode.R;
import com.simats.gcode.gcode.GCodeDetailsActivity;
import com.simats.gcode.gcode.GCodeParser;
import com.simats.gcode.gcode.PixelPreviewView;
import com.simats.gcode.gcode.GCodeRepository;

public class ToolpathPreview2DActivity extends AppCompatActivity {

    private String gcode;
    private PixelPreviewView pixelPreviewView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_2d_toolpath_preview);

        // Get G-code from repository
        gcode = GCodeRepository.getInstance().getGCode();
        
        pixelPreviewView = findViewById(R.id.pixel_preview_view);
        
        if (gcode != null && !gcode.isEmpty()) {
            GCodeParser.ParseResult result = GCodeParser.parse(gcode);
            pixelPreviewView.setParseResult(result);
        }

        ImageButton backButton = findViewById(R.id.buttonBack);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        ImageButton zoomInButton = findViewById(R.id.buttonZoomIn);
        zoomInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pixelPreviewView.zoom(1.5f);
            }
        });

        ImageButton zoomOutButton = findViewById(R.id.buttonZoomOut);
        zoomOutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pixelPreviewView.zoom(0.7f);
            }
        });

        ImageButton resetZoomButton = findViewById(R.id.buttonResetZoom);
        resetZoomButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pixelPreviewView.resetView(); // Reset both zoom and pan
            }
        });

        Button nextButton = findViewById(R.id.buttonNext);
        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ToolpathPreview2DActivity.this, com.simats.gcode.connection.ConnectionMethodActivity.class);
                startActivity(intent);
            }
        });
    }
}


package com.simats.gcode.threed;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.simats.gcode.connection.ConnectionMethodActivity;
import com.simats.gcode.R;
import com.simats.gcode.gcode.GCodeParser;
import com.simats.gcode.gcode.VoxelPreviewView;
import com.simats.gcode.gcode.GCodeRepository;

public class ThreeDToolpathPreviewActivity extends AppCompatActivity {

    private VoxelPreviewView voxelPreviewView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_3d_toolpath_preview);

        Toolbar toolbar = findViewById(R.id.toolbar_preview);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }

        // Get G-code from repository
        String gcode = GCodeRepository.getInstance().getGCode();
        voxelPreviewView = findViewById(R.id.voxel_preview_view);
        
        if (gcode != null && !gcode.isEmpty()) {
            GCodeParser.ParseResult result = GCodeParser.parse(gcode);
            voxelPreviewView.setParseResult(result);
        }

        // Initialize Control Buttons
        findViewById(R.id.zoom_in_button).setOnClickListener(v -> {
            voxelPreviewView.zoom(1.5f);
        });

        findViewById(R.id.zoom_out_button).setOnClickListener(v -> {
            voxelPreviewView.zoom(0.7f);
        });

        findViewById(R.id.more_options_button).setOnClickListener(v -> {
            voxelPreviewView.resetView(); // Optimized Reset (center + 1x zoom)
        });

        Button nextButton = findViewById(R.id.next_button_preview);
        nextButton.setOnClickListener(v -> {
            Intent intent = new Intent(ThreeDToolpathPreviewActivity.this, ConnectionMethodActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

package com.simats.gcode.threed;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.simats.gcode.ImageLoader;
import com.simats.gcode.R;

public class Controls3DActivity extends AppCompatActivity {

    private Uri imageUri;
    private Bitmap bitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_3d_controls);

        if (getIntent().hasExtra("imageUri")) {
             imageUri = Uri.parse(getIntent().getStringExtra("imageUri"));
        }

        Toolbar toolbar = findViewById(R.id.toolbar_controls);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false); // We have title in Toolbar xml? No, standard title.
            // Actually MaterialToolbar handles title well. Let's stick to standard.
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        Button nextButton = findViewById(R.id.next_button_controls);
        nextButton.setOnClickListener(v -> {
            if (imageUri != null) {
                bitmap = ImageLoader.decodeUri(getContentResolver(), imageUri);
                if (bitmap != null) {
                    // Generate dummy GCode for now or actual if logic exists
                    String gcode = GCodeHeightmap.generateGCode(bitmap, 0.1, 10); 
                    Intent intent = new Intent(Controls3DActivity.this, ThreeDToolpathPreviewActivity.class);
                    intent.putExtra("gcode", gcode);
                    startActivity(intent);
                } else {
                    Toast.makeText(Controls3DActivity.this, "Failed to load image", Toast.LENGTH_SHORT).show();
                }
            } else {
                // If no image uri, maybe proceed anyway for testing UI? 
                // The user said "running image to gcode", so likely we need it. 
                // For now, let's allow proceed for UI testing even if imageUri is null, or show toast.
                // Reverting to strict check as per previous logic, but added safety check.
                Toast.makeText(Controls3DActivity.this, "No image selected", Toast.LENGTH_SHORT).show();
                 // FOR DEBUGGING UI: remove comment below to allow next without image
                 // startActivity(new Intent(Controls3DActivity.this, ThreeDToolpathPreviewActivity.class));
            }
        });
    }
}

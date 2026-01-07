package com.simats.gcode;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.simats.gcode.threed.ThreeDToolpathPreviewActivity;
import com.simats.gcode.twod.Controls2DActivity;
import com.simats.gcode.gcode.GCodeRepository;

public class ChoosePreviewModeActivity extends AppCompatActivity {

    private Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_preview_mode);

        String imageUriString = getIntent().getStringExtra("imageUri");
        if (imageUriString != null) {
            imageUri = Uri.parse(imageUriString);
        }

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        CardView cardView2DPreview = findViewById(R.id.cardView2DPreview);
        CardView cardView3DPreview = findViewById(R.id.cardView3DPreview);

        cardView2DPreview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ChoosePreviewModeActivity.this, Controls2DActivity.class);
                // No longer passing gcode string, child will get it from Repo
                startActivity(intent);
            }
        });

        cardView3DPreview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ChoosePreviewModeActivity.this, ThreeDToolpathPreviewActivity.class);
                // No longer passing gcode string, child will get it from Repo
                startActivity(intent);
            }
        });
    }
}

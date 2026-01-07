package com.simats.gcode.twod;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.simats.gcode.R;
import com.simats.gcode.gcode.GCodeRepository;

public class Controls2DActivity extends AppCompatActivity {

    private Uri imageUri;
    private Bitmap bitmap;
    private String gcode;
    
    private CheckBox checkBoxShowToolpath;
    private CheckBox checkBoxShowGrid;
    private CheckBox checkBoxShowDimensions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_2d_controls);

        // Get G-code from repository
        gcode = GCodeRepository.getInstance().getGCode();
        
        if (gcode == null || gcode.isEmpty()) {
            Toast.makeText(this, "No G-code data available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize checkboxes
        checkBoxShowToolpath = findViewById(R.id.checkBoxShowToolpath);
        checkBoxShowGrid = findViewById(R.id.checkBoxShowGrid);
        checkBoxShowDimensions = findViewById(R.id.checkBoxShowDimensions);

        // Fix Back Arrow Navigation
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar_2d_controls);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        // Tool Size Click Listener
        findViewById(R.id.cardViewToolSize).setOnClickListener(v -> showToolSizeDialog());

        Button nextButton = findViewById(R.id.buttonNext);
        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Controls2DActivity.this, ToolpathPreview2DActivity.class);
                // No longer passing gcode string
                intent.putExtra("showToolpath", checkBoxShowToolpath.isChecked());
                intent.putExtra("showGrid", checkBoxShowGrid.isChecked());
                intent.putExtra("showDimensions", checkBoxShowDimensions.isChecked());
                
                // Pass tool size
                android.widget.TextView toolSizeTv = findViewById(R.id.textViewToolSize);
                try {
                    float toolSize = Float.parseFloat(toolSizeTv.getText().toString());
                     intent.putExtra("toolSize", toolSize);
                } catch (NumberFormatException e) {
                     intent.putExtra("toolSize", 3.0f); // Default
                }

                startActivity(intent);
            }
        });
    }

    private void showToolSizeDialog() {
        android.widget.TextView toolSizeTv = findViewById(R.id.textViewToolSize);
        android.widget.TextView unitTv = findViewById(R.id.textViewToolSizeUnit);
        
        android.widget.EditText input = new android.widget.EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setText(toolSizeTv.getText());
        input.setSelectAllOnFocus(true);

        // Styling the dialog container for better margins
        android.widget.FrameLayout container = new android.widget.FrameLayout(this);
        android.widget.FrameLayout.LayoutParams params = new  android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, 
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.leftMargin = 50; // px
        params.rightMargin = 50; // px
        input.setLayoutParams(params);
        container.addView(input);

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Enter Tool Size (mm)")
                .setView(container)
                .setPositiveButton("OK", (dialog, which) -> {
                    String val = input.getText().toString();
                    if (!val.isEmpty()) {
                        try {
                            float size = Float.parseFloat(val);
                            toolSizeTv.setText(String.valueOf(size));
                            unitTv.setText(size + " mm");
                        } catch (NumberFormatException e) {
                            Toast.makeText(this, "Invalid number", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

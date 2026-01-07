package com.simats.gcode.gcode;

import android.content.Intent;
import android.os.Bundle;
import com.simats.gcode.ChoosePreviewModeActivity;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import com.simats.gcode.R;

public class GCodeDetailsActivity extends AppCompatActivity {

    private RecyclerView gcodeRecyclerView;
    private TextView linesText;
    private TextView durationText;
    private TextView sizeText;
    private String gcode;
    private List<String> gcodeLines;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gcode_details);

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        gcodeRecyclerView = findViewById(R.id.gcode_recycler_view);
        linesText = findViewById(R.id.lines_text);
        durationText = findViewById(R.id.duration_text);
        sizeText = findViewById(R.id.size_text);
        
        Button saveButton = findViewById(R.id.save_button);
        Button previewButton = findViewById(R.id.preview_button);
        android.widget.ImageView copyButton = findViewById(R.id.copy_button);

        gcode = GCodeRepository.getInstance().getGCode();
        if (gcode != null) {
            setupRecyclerView();
            updateStats();
        }

        saveButton.setOnClickListener(v -> {
            saveGCodeToFile();
        });

        copyButton.setOnClickListener(v -> {
            if (gcode != null && !gcode.isEmpty()) {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText("G-Code", gcode);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "G-Code copied to clipboard", Toast.LENGTH_SHORT).show();
            }
        });

        previewButton.setOnClickListener(v -> {
            Intent intent = new Intent(GCodeDetailsActivity.this, ChoosePreviewModeActivity.class);
            startActivity(intent);
        });

    }



    private void setupRecyclerView() {
        if (gcode == null) return;
        
        // Split gcode into lines for efficient display
        gcodeLines = Arrays.asList(gcode.split("\n"));
        
        gcodeRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        gcodeRecyclerView.setAdapter(new GCodeAdapter(gcodeLines));
    }

    private void updateStats() {
        if (gcode == null || gcode.isEmpty()) return;

        int intentLineCount = getIntent().getIntExtra("lineCount", 0);
        double intentFileSizeKb = getIntent().getDoubleExtra("fileSizeKb", 0.0);
        double intentDurationMins = getIntent().getDoubleExtra("durationMins", 0.0);

        if (intentLineCount > 0) {
            linesText.setText(String.valueOf(intentLineCount));
            sizeText.setText(String.format(Locale.getDefault(), "%.1f KB", intentFileSizeKb));
            if (intentDurationMins < 1) {
                durationText.setText("< 1 min");
            } else {
                durationText.setText("~" + (int)intentDurationMins + " min");
            }
        } else {
            // Fallback to local calculation
            int lineCount = gcodeLines != null ? gcodeLines.size() : 0;
            linesText.setText(String.valueOf(lineCount));

            long sizeInBytes = gcode.getBytes().length;
            String sizeFormatted;
            if (sizeInBytes < 1024) {
                sizeFormatted = sizeInBytes + " B";
            } else {
                sizeFormatted = String.format(Locale.getDefault(), "%.1f KB", sizeInBytes / 1024.0);
            }
            sizeText.setText(sizeFormatted);

            int totalSeconds = (int) (lineCount * 3.5);
            int minutes = totalSeconds / 60;
            if (minutes < 1) {
                durationText.setText("< 1 min");
            } else {
                durationText.setText("~" + minutes + " min");
            }
        }
    }

    private void saveGCodeToFile() {
        if (gcode == null || gcode.isEmpty()) {
            Toast.makeText(this, "No G-code to save", Toast.LENGTH_SHORT).show();
            return;
        }

        String fileName = "gcode_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".txt";
        File documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        if (!documentsDir.exists()) {
            documentsDir.mkdirs();
        }
        File file = new File(documentsDir, fileName);

        Toast.makeText(this, "Saving G-code...", Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(gcode.getBytes());
                runOnUiThread(() -> {
                    Toast.makeText(this, "G-code saved to Documents folder", Toast.LENGTH_LONG).show();
                    Log.d("GCodeDetails", "Saved to: " + file.getAbsolutePath());
                });
            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Failed to save G-code: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    // Adapter for G-code lines
    private static class GCodeAdapter extends RecyclerView.Adapter<GCodeAdapter.ViewHolder> {
        private final List<String> lines;

        GCodeAdapter(List<String> lines) {
            this.lines = lines;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_gcode_line, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.textView.setText(lines.get(position));
        }

        @Override
        public int getItemCount() {
            return lines.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView textView;
            ViewHolder(View itemView) {
                super(itemView);
                textView = itemView.findViewById(R.id.gcode_line_text);
            }
        }
    }
}

package com.simats.gcode;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import com.simats.gcode.gcode.GCodeParametersActivity;

public class FileBrowserActivity extends AppCompatActivity implements FileAdapter.OnFileClickListener {

    private RecyclerView recyclerView;
    private FileAdapter fileAdapter;
    private File currentDirectory;
    private final File rootDirectory = new File(Environment.getExternalStorageDirectory(), Environment.DIRECTORY_DOCUMENTS);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_browser);

        Toolbar toolbar = findViewById(R.id.toolbar_files);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerView = findViewById(R.id.files_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Start at the user's Documents directory
        displayFiles(rootDirectory);

        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void displayFiles(File directory) {
        currentDirectory = directory;
        setTitle(directory.getName());

        File[] filesArray = directory.listFiles();
        if (filesArray == null) {
            Toast.makeText(this, "Cannot access this directory.", Toast.LENGTH_SHORT).show();
            return;
        }

        List<File> files = Arrays.asList(filesArray);
        Collections.sort(files, (f1, f2) -> {
            if (f1.isDirectory() != f2.isDirectory()) {
                return f1.isDirectory() ? -1 : 1;
            }
            return f1.getName().compareToIgnoreCase(f2.getName());
        });

        fileAdapter = new FileAdapter(this, files, this);
        recyclerView.setAdapter(fileAdapter);
    }

    @Override
    public void onFileClick(File file) {
        if (file.isDirectory()) {
            displayFiles(file);
        } else {
            // When a file is selected, pass it to the GCodeParametersActivity
            navigateToParameters(file);
        }
    }

    private void navigateToParameters(File file) {
        Intent intent = new Intent(FileBrowserActivity.this, GCodeParametersActivity.class);
        intent.putExtra("imageUri", Uri.fromFile(file).toString());
        startActivity(intent);
        finish(); // Close the file browser after selection
    }

    @Override
    public boolean onSupportNavigateUp() {
        if (currentDirectory != null && !currentDirectory.equals(rootDirectory)) {
            displayFiles(currentDirectory.getParentFile());
            return true;
        }
        return super.onSupportNavigateUp();
    }
}

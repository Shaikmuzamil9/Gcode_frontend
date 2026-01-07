package com.simats.gcode;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.ViewHolder> {

    private final Context context;
    private final List<Uri> imageUris;
    private int selectedPosition = -1;

    public GalleryAdapter(Context context, List<Uri> imageUris) {
        this.context = context;
        this.imageUris = imageUris;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_gallery_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Uri imageUri = imageUris.get(position);
        Glide.with(context).load(imageUri).into(holder.imageView);

        holder.itemView.setOnClickListener(v -> {
            if (selectedPosition == position) {
                selectedPosition = -1; // Deselect
            } else {
                selectedPosition = position;
            }
            notifyDataSetChanged();
        });

        if (selectedPosition == position) {
            holder.selectionOverlay.setVisibility(View.VISIBLE);
            holder.checkmark.setVisibility(View.VISIBLE);
        } else {
            holder.selectionOverlay.setVisibility(View.GONE);
            holder.checkmark.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return imageUris.size();
    }

    public Uri getSelectedImage() {
        if (selectedPosition != -1) {
            return imageUris.get(selectedPosition);
        }
        return null;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        View selectionOverlay;
        ImageView checkmark;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.gallery_image);
            selectionOverlay = itemView.findViewById(R.id.selection_overlay);
            checkmark = itemView.findViewById(R.id.checkmark);
        }
    }
}

package com.simats.gcode;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.net.Uri;
import android.util.Log;
import android.webkit.MimeTypeMap;

import com.caverock.androidsvg.SVG;

import java.io.IOException;
import java.io.InputStream;

public class ImageLoader {

    public static Bitmap decodeUri(ContentResolver contentResolver, Uri imageUri) {
        String fileExtension = getFileExtension(contentResolver, imageUri);
        if (fileExtension == null) return null;

        try (InputStream inputStream = contentResolver.openInputStream(imageUri)) {
            if (inputStream == null) return null;

            if ("svg".equalsIgnoreCase(fileExtension)) {
                return decodeSvg(inputStream);
            } else if ("tiff".equalsIgnoreCase(fileExtension) || "tif".equalsIgnoreCase(fileExtension)) {
                Log.e("ImageLoader", "TIFF format is not supported.");
                return null;
            } else {
                return BitmapFactory.decodeStream(inputStream);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static Bitmap decodeSvg(InputStream inputStream) {
        try {
            SVG svg = SVG.getFromInputStream(inputStream);
            if (svg.getDocumentWidth() != -1) {
                Bitmap bitmap = Bitmap.createBitmap((int) Math.ceil(svg.getDocumentWidth()), (int) Math.ceil(svg.getDocumentHeight()), Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                svg.renderToCanvas(canvas);
                return bitmap;
            } else {
                return null; // Or handle differently
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String getFileExtension(ContentResolver contentResolver, Uri uri) {
        String extension;
        if (ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())) {
            MimeTypeMap mime = MimeTypeMap.getSingleton();
            extension = mime.getExtensionFromMimeType(contentResolver.getType(uri));
        } else {
            extension = MimeTypeMap.getFileExtensionFromUrl(uri.toString());
        }
        return extension;
    }
}

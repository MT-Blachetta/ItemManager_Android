package com.itemregister.app.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ImageUtil {

    private static final int MAX_IMAGE_DIMENSION = 1024;
    private static final int JPEG_QUALITY = 85;

    public static String encodeToBase64(Context context, Uri imageUri) throws IOException {
        InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
        if (inputStream == null) throw new IOException("Cannot open image URI");

        Bitmap original = BitmapFactory.decodeStream(inputStream);
        inputStream.close();
        if (original == null) throw new IOException("Cannot decode image");

        Bitmap scaled = scaleBitmap(original);
        if (scaled != original) original.recycle();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, baos);
        scaled.recycle();

        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
    }

    public static Bitmap decodeBase64(String base64) {
        if (base64 == null || base64.isEmpty()) return null;
        byte[] bytes = Base64.decode(base64, Base64.NO_WRAP);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

    private static Bitmap scaleBitmap(Bitmap bitmap) {
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        if (w <= MAX_IMAGE_DIMENSION && h <= MAX_IMAGE_DIMENSION) return bitmap;

        float scale = Math.min((float) MAX_IMAGE_DIMENSION / w, (float) MAX_IMAGE_DIMENSION / h);
        return Bitmap.createScaledBitmap(bitmap, (int)(w * scale), (int)(h * scale), true);
    }

    public static String getMimeType(String filename) {
        if (filename == null) return "image/jpeg";
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".webp")) return "image/webp";
        return "image/jpeg";
    }
}

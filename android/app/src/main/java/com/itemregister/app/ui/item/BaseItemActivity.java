package com.itemregister.app.ui.item;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.itemregister.app.R;
import com.itemregister.app.model.CategoryModel;
import com.itemregister.app.util.ImageUtil;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public abstract class BaseItemActivity extends AppCompatActivity {

    protected String encodedImageData;
    protected String imageMimeType = "image/jpeg";
    protected Long selectedCategoryId;
    protected String selectedCategoryName = "None";
    protected Uri cameraImageUri;

    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Uri> cameraLauncher;
    private ActivityResultLauncher<String[]> permissionLauncher;

    protected abstract ImageView getImagePreview();
    protected abstract TextView getImageHint();
    protected abstract TextInputEditText getTagsField();
    protected abstract ChipGroup getTagChipGroup();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) processImageUri(uri);
                    }
                }
        );

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && cameraImageUri != null) processImageUri(cameraImageUri);
                }
        );

        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    Boolean camera = result.getOrDefault(Manifest.permission.CAMERA, false);
                    if (Boolean.TRUE.equals(camera)) launchCamera();
                    else Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show();
                }
        );
    }

    protected void showImagePicker() {
        new AlertDialog.Builder(this)
                .setTitle("Choose image source")
                .setItems(new String[]{
                        getString(R.string.action_take_photo),
                        getString(R.string.action_choose_image),
                        getString(R.string.action_remove_image)
                }, (dialog, which) -> {
                    if (which == 0) requestCameraPermissionAndLaunch();
                    else if (which == 1) launchGallery();
                    else removeImage();
                })
                .show();
    }

    protected void requestCameraPermissionAndLaunch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            permissionLauncher.launch(new String[]{Manifest.permission.CAMERA});
        }
    }

    private void launchCamera() {
        File photoFile;
        try {
            photoFile = createImageFile();
        } catch (IOException e) {
            Toast.makeText(this, "Cannot create image file", Toast.LENGTH_SHORT).show();
            return;
        }
        cameraImageUri = FileProvider.getUriForFile(this,
                getPackageName() + ".fileprovider", photoFile);
        cameraLauncher.launch(cameraImageUri);
    }

    private void launchGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }

    private File createImageFile() throws IOException {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File storageDir = getExternalCacheDir();
        return File.createTempFile("IMG_" + timestamp, ".jpg", storageDir);
    }

    private void processImageUri(Uri uri) {
        try {
            encodedImageData = ImageUtil.encodeToBase64(this, uri);
            imageMimeType = "image/jpeg";
            Bitmap bmp = ImageUtil.decodeBase64(encodedImageData);
            if (bmp != null) {
                getImagePreview().setImageBitmap(bmp);
                getImagePreview().setScaleType(ImageView.ScaleType.CENTER_CROP);
                if (getImageHint() != null) getImageHint().setVisibility(View.GONE);
            }
        } catch (IOException e) {
            Toast.makeText(this, "Failed to load image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void removeImage() {
        encodedImageData = null;
        imageMimeType = null;
        getImagePreview().setImageDrawable(null);
        getImagePreview().setBackgroundColor(
                ContextCompat.getColor(this, R.color.image_placeholder));
        if (getImageHint() != null) getImageHint().setVisibility(View.VISIBLE);
    }

    protected void updateTagChips(String tagsText) {
        ChipGroup group = getTagChipGroup();
        group.removeAllViews();
        if (tagsText == null || tagsText.trim().isEmpty()) return;
        String[] parts = tagsText.split(",");
        for (String part : parts) {
            String tag = part.trim();
            if (!tag.isEmpty()) {
                Chip chip = new Chip(this);
                chip.setText(tag);
                chip.setCloseIconVisible(true);
                chip.setOnCloseIconClickListener(v -> {
                    group.removeView(chip);
                    rebuildTagsField();
                });
                group.addView(chip);
            }
        }
    }

    private void rebuildTagsField() {
        ChipGroup group = getTagChipGroup();
        TextInputEditText field = getTagsField();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < group.getChildCount(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(((Chip) group.getChildAt(i)).getText());
        }
        field.setText(sb.toString());
    }

    protected List<String> parseTags(String tagsText) {
        List<String> tags = new ArrayList<>();
        if (tagsText == null || tagsText.trim().isEmpty()) return tags;
        for (String tag : tagsText.split(",")) {
            String t = tag.trim().toLowerCase(Locale.getDefault());
            if (!t.isEmpty() && !tags.contains(t)) tags.add(t);
        }
        return tags;
    }
}

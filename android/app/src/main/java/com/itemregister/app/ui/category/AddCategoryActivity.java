package com.itemregister.app.ui.category;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.itemregister.app.R;
import com.itemregister.app.api.ApiClient;
import com.itemregister.app.databinding.ActivityAddCategoryBinding;
import com.itemregister.app.model.CategoryModel;
import com.itemregister.app.model.CategoryRequest;
import com.itemregister.app.ui.item.CategoryPickerDialog;
import com.itemregister.app.util.ImageUtil;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddCategoryActivity extends AppCompatActivity {

    private ActivityAddCategoryBinding binding;
    private String encodedImageData;
    private String imageMimeType = "image/jpeg";
    private String encodedIconData;
    private String iconMimeType = "image/jpeg";
    private Long selectedParentId;
    private String selectedParentName = "None";
    private Uri cameraImageUri;
    private boolean pickingIcon = false;

    private ActivityResultLauncher<Uri> cameraLauncher;
    private ActivityResultLauncher<String[]> permLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddCategoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && cameraImageUri != null) processImageUri(cameraImageUri, pickingIcon);
                }
        );

        permLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    if (Boolean.TRUE.equals(result.getOrDefault(Manifest.permission.CAMERA, false))) {
                        launchCamera();
                    }
                }
        );

        binding.btnTakePhoto.setOnClickListener(v -> {
            pickingIcon = false;
            requestCameraAndLaunch();
        });

        binding.btnChooseImage.setOnClickListener(v -> {
            pickingIcon = false;
            launchGallery(100);
        });

        binding.btnChooseIcon.setOnClickListener(v -> {
            pickingIcon = true;
            launchGallery(101);
        });

        binding.btnSelectParent.setOnClickListener(v ->
                CategoryPickerDialog.newInstance((id, name) -> {
                    selectedParentId = id;
                    selectedParentName = name;
                    binding.tvParentCategory.setText(name);
                }).show(getSupportFragmentManager(), "parent_picker")
        );

        binding.btnSave.setOnClickListener(v -> saveCategory());
    }

    private void requestCameraAndLaunch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            permLauncher.launch(new String[]{Manifest.permission.CAMERA});
        }
    }

    private void launchCamera() {
        File photoFile;
        try {
            String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            photoFile = File.createTempFile("IMG_" + ts, ".jpg", getExternalCacheDir());
        } catch (IOException e) {
            Toast.makeText(this, "Cannot create image file", Toast.LENGTH_SHORT).show();
            return;
        }
        cameraImageUri = FileProvider.getUriForFile(this,
                getPackageName() + ".fileprovider", photoFile);
        cameraLauncher.launch(cameraImageUri);
    }

    private void launchGallery(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, requestCode);
    }

    private void processImageUri(Uri uri, boolean isIcon) {
        try {
            String encoded = ImageUtil.encodeToBase64(this, uri);
            Bitmap bmp = ImageUtil.decodeBase64(encoded);
            if (isIcon) {
                encodedIconData = encoded;
                iconMimeType = "image/jpeg";
                if (bmp != null) binding.ivCategoryIcon.setImageBitmap(bmp);
            } else {
                encodedImageData = encoded;
                imageMimeType = "image/jpeg";
                if (bmp != null) binding.ivCategoryImage.setImageBitmap(bmp);
            }
        } catch (IOException e) {
            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveCategory() {
        String name = binding.etName.getText() != null ?
                binding.etName.getText().toString().trim() : "";
        if (name.isEmpty()) {
            binding.etName.setError("Name is required");
            return;
        }

        CategoryRequest request = new CategoryRequest();
        request.name = name;
        request.description = binding.etDescription.getText() != null ?
                binding.etDescription.getText().toString().trim() : null;
        request.imageData = encodedImageData;
        request.imageMimeType = imageMimeType;
        request.iconData = encodedIconData;
        request.iconMimeType = iconMimeType;
        request.parentId = selectedParentId;

        binding.loadingOverlay.setVisibility(View.VISIBLE);
        binding.btnSave.setEnabled(false);

        ApiClient.getInstance().getApiService().createCategory(request)
                .enqueue(new Callback<CategoryModel>() {
                    @Override
                    public void onResponse(Call<CategoryModel> call, Response<CategoryModel> response) {
                        binding.loadingOverlay.setVisibility(View.GONE);
                        binding.btnSave.setEnabled(true);
                        if (response.isSuccessful()) {
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            Toast.makeText(AddCategoryActivity.this,
                                    "Failed to save category", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<CategoryModel> call, Throwable t) {
                        binding.loadingOverlay.setVisibility(View.GONE);
                        binding.btnSave.setEnabled(true);
                        Toast.makeText(AddCategoryActivity.this,
                                "Connection error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            boolean icon = (requestCode == 101);
            processImageUri(data.getData(), icon);
        }
    }
}

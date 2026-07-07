package com.itemregister.app.ui.item;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.itemregister.app.R;
import com.itemregister.app.api.ApiClient;
import com.itemregister.app.databinding.ActivityAddItemBinding;
import com.itemregister.app.model.ItemModel;
import com.itemregister.app.model.ItemRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddItemActivity extends BaseItemActivity {

    private ActivityAddItemBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddItemBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        binding.btnTakePhoto.setOnClickListener(v -> requestCameraPermissionAndLaunch());
        binding.btnChooseImage.setOnClickListener(v -> {
            Intent intent = new android.content.Intent(
                    android.content.Intent.ACTION_PICK,
                    android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            intent.setType("image/*");
            startActivityForResult(intent, 200);
        });
        binding.ivPreview.setOnClickListener(v -> showImagePicker());

        binding.etTags.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable s) {
                updateTagChips(s.toString());
            }
        });

        binding.btnSelectCategory.setOnClickListener(v ->
                CategoryPickerDialog.newInstance((id, name) -> {
                    selectedCategoryId = id;
                    selectedCategoryName = name;
                    binding.tvSelectedCategory.setText(name);
                }).show(getSupportFragmentManager(), "category_picker")
        );

        binding.btnSave.setOnClickListener(v -> saveItem());
    }

    private void saveItem() {
        String name = binding.etName.getText() != null ?
                binding.etName.getText().toString().trim() : "";
        if (name.isEmpty()) {
            binding.etName.setError("Name is required");
            return;
        }

        ItemRequest request = new ItemRequest();
        request.name = name;
        request.description = binding.etDescription.getText() != null ?
                binding.etDescription.getText().toString().trim() : null;
        request.tags = parseTags(binding.etTags.getText() != null ?
                binding.etTags.getText().toString() : "");
        request.imageData = encodedImageData;
        request.imageMimeType = imageMimeType;
        request.categoryId = selectedCategoryId;

        binding.loadingOverlay.setVisibility(View.VISIBLE);
        binding.btnSave.setEnabled(false);

        ApiClient.getInstance().getApiService().createItem(request)
                .enqueue(new Callback<ItemModel>() {
                    @Override
                    public void onResponse(Call<ItemModel> call, Response<ItemModel> response) {
                        binding.loadingOverlay.setVisibility(View.GONE);
                        binding.btnSave.setEnabled(true);
                        if (response.isSuccessful()) {
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            Toast.makeText(AddItemActivity.this,
                                    "Failed to save item", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ItemModel> call, Throwable t) {
                        binding.loadingOverlay.setVisibility(View.GONE);
                        binding.btnSave.setEnabled(true);
                        Toast.makeText(AddItemActivity.this,
                                "Connection error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected ImageView getImagePreview() { return binding.ivPreview; }
    @Override
    protected TextView getImageHint() { return binding.tvImageHint; }
    @Override
    protected TextInputEditText getTagsField() { return binding.etTags; }
    @Override
    protected ChipGroup getTagChipGroup() { return binding.chipGroupTagPreview; }

    // Handle gallery pick via startActivityForResult fallback
    @Override
    protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 200 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            try {
                encodedImageData = com.itemregister.app.util.ImageUtil.encodeToBase64(this, data.getData());
                imageMimeType = "image/jpeg";
                android.graphics.Bitmap bmp = com.itemregister.app.util.ImageUtil.decodeBase64(encodedImageData);
                if (bmp != null) {
                    binding.ivPreview.setImageBitmap(bmp);
                    binding.tvImageHint.setVisibility(View.GONE);
                }
            } catch (Exception e) {
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }
}

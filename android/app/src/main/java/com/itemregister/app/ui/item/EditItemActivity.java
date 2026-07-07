package com.itemregister.app.ui.item;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.itemregister.app.R;
import com.itemregister.app.api.ApiClient;
import com.itemregister.app.databinding.ActivityEditItemBinding;
import com.itemregister.app.model.ItemModel;
import com.itemregister.app.model.ItemRequest;
import com.itemregister.app.util.ImageUtil;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditItemActivity extends BaseItemActivity {

    public static final String EXTRA_ITEM_ID = "item_id";

    private ActivityEditItemBinding binding;
    private long itemId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditItemBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        itemId = getIntent().getLongExtra(EXTRA_ITEM_ID, -1);
        if (itemId == -1) {
            Toast.makeText(this, "Invalid item", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.btnTakePhoto.setOnClickListener(v -> requestCameraPermissionAndLaunch());
        binding.btnChooseImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK,
                    android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            intent.setType("image/*");
            startActivityForResult(intent, 200);
        });
        binding.ivPreview.setOnClickListener(v -> showImagePicker());

        binding.etTags.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable s) { updateTagChips(s.toString()); }
        });

        binding.btnSelectCategory.setOnClickListener(v ->
                CategoryPickerDialog.newInstance((id, name) -> {
                    selectedCategoryId = id;
                    selectedCategoryName = name;
                    binding.tvSelectedCategory.setText(name);
                }).show(getSupportFragmentManager(), "category_picker")
        );

        binding.btnSave.setOnClickListener(v -> saveItem());
        binding.btnDelete.setOnClickListener(v -> confirmDelete());

        loadItem();
    }

    private void loadItem() {
        binding.loadingOverlay.setVisibility(View.VISIBLE);
        ApiClient.getInstance().getApiService().getItem(itemId)
                .enqueue(new Callback<ItemModel>() {
                    @Override
                    public void onResponse(Call<ItemModel> call, Response<ItemModel> response) {
                        binding.loadingOverlay.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null) {
                            populateFields(response.body());
                        } else {
                            Toast.makeText(EditItemActivity.this, "Item not found", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    }

                    @Override
                    public void onFailure(Call<ItemModel> call, Throwable t) {
                        binding.loadingOverlay.setVisibility(View.GONE);
                        Toast.makeText(EditItemActivity.this,
                                "Connection error", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
    }

    private void populateFields(ItemModel item) {
        binding.etName.setText(item.name);
        binding.etDescription.setText(item.description);

        if (item.tags != null && !item.tags.isEmpty()) {
            String tagsText = String.join(", ", item.tags);
            binding.etTags.setText(tagsText);
            updateTagChips(tagsText);
        }

        if (item.categoryId != null) {
            selectedCategoryId = item.categoryId;
            selectedCategoryName = item.categoryName != null ? item.categoryName : "None";
            binding.tvSelectedCategory.setText(selectedCategoryName);
        }

        if (item.imageData != null && !item.imageData.isEmpty()) {
            encodedImageData = item.imageData;
            imageMimeType = item.imageMimeType;
            Bitmap bmp = ImageUtil.decodeBase64(item.imageData);
            if (bmp != null) {
                binding.ivPreview.setImageBitmap(bmp);
                binding.tvImageHint.setVisibility(View.GONE);
            }
        } else {
            binding.tvImageHint.setVisibility(View.VISIBLE);
        }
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

        ApiClient.getInstance().getApiService().updateItem(itemId, request)
                .enqueue(new Callback<ItemModel>() {
                    @Override
                    public void onResponse(Call<ItemModel> call, Response<ItemModel> response) {
                        binding.loadingOverlay.setVisibility(View.GONE);
                        binding.btnSave.setEnabled(true);
                        if (response.isSuccessful()) {
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            Toast.makeText(EditItemActivity.this,
                                    "Failed to save", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ItemModel> call, Throwable t) {
                        binding.loadingOverlay.setVisibility(View.GONE);
                        binding.btnSave.setEnabled(true);
                        Toast.makeText(EditItemActivity.this,
                                "Connection error", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Item")
                .setMessage(R.string.msg_confirm_delete_item)
                .setPositiveButton("Delete", (dialog, which) -> deleteItem())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteItem() {
        binding.loadingOverlay.setVisibility(View.VISIBLE);
        ApiClient.getInstance().getApiService().deleteItem(itemId)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        binding.loadingOverlay.setVisibility(View.GONE);
                        if (response.isSuccessful()) {
                            Intent result = new Intent();
                            result.putExtra("deleted", true);
                            setResult(RESULT_OK, result);
                            finish();
                        } else {
                            Toast.makeText(EditItemActivity.this,
                                    "Failed to delete", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        binding.loadingOverlay.setVisibility(View.GONE);
                        Toast.makeText(EditItemActivity.this,
                                "Connection error", Toast.LENGTH_SHORT).show();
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 200 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            try {
                encodedImageData = com.itemregister.app.util.ImageUtil.encodeToBase64(this, data.getData());
                imageMimeType = "image/jpeg";
                Bitmap bmp = ImageUtil.decodeBase64(encodedImageData);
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

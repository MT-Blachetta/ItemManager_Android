package com.itemregister.app.ui.filter;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.itemregister.app.api.ApiClient;
import com.itemregister.app.databinding.ActivityFilterBinding;
import com.itemregister.app.ui.item.CategoryPickerDialog;
import com.itemregister.app.util.FilterState;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FilterActivity extends AppCompatActivity {

    private ActivityFilterBinding binding;
    private Long selectedCategoryId;
    private String selectedCategoryName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFilterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        loadCurrentFilters();
        loadAvailableTags();

        binding.btnPickCategory.setOnClickListener(v ->
                CategoryPickerDialog.newInstance((id, name) -> {
                    selectedCategoryId = id;
                    selectedCategoryName = name;
                    binding.tvCategoryFilterValue.setText(name);
                }).show(getSupportFragmentManager(), "cat_filter_picker")
        );

        binding.btnClearCategory.setOnClickListener(v -> {
            selectedCategoryId = null;
            selectedCategoryName = null;
            binding.tvCategoryFilterValue.setText("Any category");
        });

        binding.btnApplyFilters.setOnClickListener(v -> applyFilters());

        binding.btnResetAll.setOnClickListener(v -> {
            FilterState.getInstance().reset();
            setResult(RESULT_OK);
            finish();
        });
    }

    private void loadCurrentFilters() {
        FilterState fs = FilterState.getInstance();
        if (fs.nameFilter != null) binding.etNameFilter.setText(fs.nameFilter);
        if (fs.categoryIdFilter != null) {
            selectedCategoryId = fs.categoryIdFilter;
            selectedCategoryName = fs.categoryNameFilter;
            binding.tvCategoryFilterValue.setText(
                    selectedCategoryName != null ? selectedCategoryName : "Selected");
        }
        if (fs.tagFilter != null) binding.etTagFilter.setText(fs.tagFilter);
    }

    private void loadAvailableTags() {
        ApiClient.getInstance().getApiService().getAllTags()
                .enqueue(new Callback<List<String>>() {
                    @Override
                    public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                        binding.progressTags.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null) {
                            buildTagChips(response.body());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<String>> call, Throwable t) {
                        binding.progressTags.setVisibility(View.GONE);
                    }
                });
    }

    private void buildTagChips(List<String> tags) {
        binding.chipGroupAvailableTags.removeAllViews();
        FilterState fs = FilterState.getInstance();
        for (String tag : tags) {
            Chip chip = new Chip(this);
            chip.setText(tag);
            chip.setCheckable(true);
            chip.setChecked(tag.equals(fs.tagFilter));
            chip.setOnCheckedChangeListener((v, checked) -> {
                if (checked) binding.etTagFilter.setText(tag);
                else if (tag.equals(binding.etTagFilter.getText() != null ?
                        binding.etTagFilter.getText().toString() : "")) {
                    binding.etTagFilter.setText("");
                }
            });
            binding.chipGroupAvailableTags.addView(chip);
        }
    }

    private void applyFilters() {
        FilterState fs = FilterState.getInstance();
        String name = binding.etNameFilter.getText() != null ?
                binding.etNameFilter.getText().toString().trim() : "";
        String tag = binding.etTagFilter.getText() != null ?
                binding.etTagFilter.getText().toString().trim() : "";

        fs.nameFilter = name.isEmpty() ? null : name;
        fs.categoryIdFilter = selectedCategoryId;
        fs.categoryNameFilter = selectedCategoryName;
        fs.tagFilter = tag.isEmpty() ? null : tag;

        setResult(RESULT_OK);
        finish();
    }
}

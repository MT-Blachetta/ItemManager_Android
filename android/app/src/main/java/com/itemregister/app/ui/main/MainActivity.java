package com.itemregister.app.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.itemregister.app.R;
import com.itemregister.app.adapter.ItemAdapter;
import com.itemregister.app.api.ApiClient;
import com.itemregister.app.api.ApiService;
import com.itemregister.app.databinding.ActivityMainBinding;
import com.itemregister.app.model.ItemModel;
import com.itemregister.app.ui.category.AddCategoryActivity;
import com.itemregister.app.ui.filter.FilterActivity;
import com.itemregister.app.ui.item.AddItemActivity;
import com.itemregister.app.ui.item.EditItemActivity;
import com.itemregister.app.util.FilterState;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private ItemAdapter adapter;
    private ApiService apiService;
    private boolean fabMenuOpen = false;

    private static final int REQUEST_FILTER = 100;
    private static final int REQUEST_ADD_ITEM = 101;
    private static final int REQUEST_ADD_CATEGORY = 102;
    private static final int REQUEST_EDIT_ITEM = 103;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        apiService = ApiClient.getInstance().getApiService();

        setupRecyclerView();
        setupFabMenu();
        setupFilterButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadItems();
    }

    private void setupRecyclerView() {
        adapter = new ItemAdapter(new ItemAdapter.OnItemClickListener() {
            @Override
            public void onSingleClick(ItemModel item) {
                // Single tap: show brief info via toast or open detail
            }

            @Override
            public void onDoubleClick(ItemModel item) {
                Intent intent = new Intent(MainActivity.this, EditItemActivity.class);
                intent.putExtra(EditItemActivity.EXTRA_ITEM_ID, item.id);
                startActivityForResult(intent, REQUEST_EDIT_ITEM);
            }
        });

        binding.recyclerItems.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerItems.setAdapter(adapter);
    }

    private void setupFabMenu() {
        binding.fabMain.setOnClickListener(v -> toggleFabMenu());

        binding.fabAddItem.setOnClickListener(v -> {
            closeFabMenu();
            Intent intent = new Intent(this, AddItemActivity.class);
            startActivityForResult(intent, REQUEST_ADD_ITEM);
        });

        binding.fabAddCategory.setOnClickListener(v -> {
            closeFabMenu();
            Intent intent = new Intent(this, AddCategoryActivity.class);
            startActivityForResult(intent, REQUEST_ADD_CATEGORY);
        });
    }

    private void toggleFabMenu() {
        fabMenuOpen = !fabMenuOpen;
        int visibility = fabMenuOpen ? View.VISIBLE : View.GONE;
        binding.fabItemRow.setVisibility(visibility);
        binding.fabCategoryRow.setVisibility(visibility);

        float rotation = fabMenuOpen ? 45f : 0f;
        binding.fabMain.animate().rotation(rotation).setDuration(200).start();
    }

    private void closeFabMenu() {
        if (fabMenuOpen) toggleFabMenu();
    }

    private void setupFilterButtons() {
        binding.btnFilter.setOnClickListener(v -> {
            Intent intent = new Intent(this, FilterActivity.class);
            startActivityForResult(intent, REQUEST_FILTER);
        });

        binding.btnResetFilters.setOnClickListener(v -> {
            FilterState.getInstance().reset();
            updateFilterIndicator();
            loadItems();
            Toast.makeText(this, R.string.msg_filters_reset, Toast.LENGTH_SHORT).show();
        });
    }

    private void loadItems() {
        binding.loadingOverlay.setVisibility(View.VISIBLE);
        FilterState fs = FilterState.getInstance();

        String name = (fs.nameFilter != null && !fs.nameFilter.isEmpty()) ? fs.nameFilter : null;
        Long categoryId = fs.categoryIdFilter;
        String tag = (fs.tagFilter != null && !fs.tagFilter.isEmpty()) ? fs.tagFilter : null;

        apiService.getItems(name, categoryId, tag).enqueue(new Callback<List<ItemModel>>() {
            @Override
            public void onResponse(Call<List<ItemModel>> call, Response<List<ItemModel>> response) {
                binding.loadingOverlay.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<ItemModel> items = response.body();
                    adapter.setItems(items);
                    binding.recyclerItems.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
                    binding.layoutEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    showError("Failed to load items");
                }
            }

            @Override
            public void onFailure(Call<List<ItemModel>> call, Throwable t) {
                binding.loadingOverlay.setVisibility(View.GONE);
                showError("Connection error: " + t.getMessage());
            }
        });
    }

    private void updateFilterIndicator() {
        FilterState fs = FilterState.getInstance();
        if (fs.isActive()) {
            binding.tvActiveFilters.setVisibility(View.VISIBLE);
            StringBuilder sb = new StringBuilder("Active filters: ");
            if (fs.nameFilter != null && !fs.nameFilter.isEmpty())
                sb.append("name=\"").append(fs.nameFilter).append("\" ");
            if (fs.categoryNameFilter != null)
                sb.append("category=\"").append(fs.categoryNameFilter).append("\" ");
            if (fs.tagFilter != null && !fs.tagFilter.isEmpty())
                sb.append("tag=\"").append(fs.tagFilter).append("\"");
            binding.tvActiveFilters.setText(sb.toString().trim());
        } else {
            binding.tvActiveFilters.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_FILTER) {
                updateFilterIndicator();
                loadItems();
            } else if (requestCode == REQUEST_ADD_ITEM) {
                Toast.makeText(this, R.string.msg_item_saved, Toast.LENGTH_SHORT).show();
                loadItems();
            } else if (requestCode == REQUEST_ADD_CATEGORY) {
                Toast.makeText(this, R.string.msg_category_saved, Toast.LENGTH_SHORT).show();
            } else if (requestCode == REQUEST_EDIT_ITEM) {
                if (data != null && data.getBooleanExtra("deleted", false)) {
                    Toast.makeText(this, R.string.msg_item_deleted, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, R.string.msg_item_saved, Toast.LENGTH_SHORT).show();
                }
                loadItems();
            }
        }
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}

package com.itemregister.app.ui.item;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.itemregister.app.api.ApiClient;
import com.itemregister.app.model.CategoryModel;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryPickerDialog extends DialogFragment {

    public interface CategoryPickListener {
        void onCategoryPicked(Long categoryId, String categoryName);
    }

    private CategoryPickListener listener;
    private List<CategoryModel> categories = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    public static CategoryPickerDialog newInstance(CategoryPickListener listener) {
        CategoryPickerDialog dialog = new CategoryPickerDialog();
        dialog.listener = listener;
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(requireContext())
                .inflate(android.R.layout.activity_list_item, null);

        ListView listView = new ListView(requireContext());
        listView.setPadding(0, 16, 0, 0);
        adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, new ArrayList<>());
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, v, position, id) -> {
            CategoryModel cat = categories.get(position);
            if (listener != null) listener.onCategoryPicked(cat.id, cat.name);
            dismiss();
        });

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Select Category")
                .setView(listView)
                .setNegativeButton("Cancel", null)
                .create();

        loadCategories();
        return dialog;
    }

    private void loadCategories() {
        ApiClient.getInstance().getApiService().getCategories()
                .enqueue(new Callback<List<CategoryModel>>() {
                    @Override
                    public void onResponse(Call<List<CategoryModel>> call,
                                           Response<List<CategoryModel>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            categories.clear();
                            categories.addAll(response.body());
                            List<String> names = new ArrayList<>();
                            for (CategoryModel c : categories) names.add(c.name);
                            adapter.clear();
                            adapter.addAll(names);
                            adapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<CategoryModel>> call, Throwable t) {
                        Toast.makeText(getContext(), "Failed to load categories", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}

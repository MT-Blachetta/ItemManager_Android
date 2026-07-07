package com.itemregister.app.api;

import com.itemregister.app.model.CategoryModel;
import com.itemregister.app.model.CategoryRequest;
import com.itemregister.app.model.ItemModel;
import com.itemregister.app.model.ItemRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // Items
    @GET("api/items")
    Call<List<ItemModel>> getItems(
            @Query("name") String name,
            @Query("categoryId") Long categoryId,
            @Query("tag") String tag
    );

    @GET("api/items/{id}")
    Call<ItemModel> getItem(@Path("id") long id);

    @GET("api/items/tags")
    Call<List<String>> getAllTags();

    @POST("api/items")
    Call<ItemModel> createItem(@Body ItemRequest request);

    @PUT("api/items/{id}")
    Call<ItemModel> updateItem(@Path("id") long id, @Body ItemRequest request);

    @DELETE("api/items/{id}")
    Call<Void> deleteItem(@Path("id") long id);

    // Categories
    @GET("api/categories")
    Call<List<CategoryModel>> getCategories();

    @GET("api/categories/tree")
    Call<CategoryModel> getCategoryTree();

    @GET("api/categories/{id}")
    Call<CategoryModel> getCategory(@Path("id") long id);

    @POST("api/categories")
    Call<CategoryModel> createCategory(@Body CategoryRequest request);

    @PUT("api/categories/{id}")
    Call<CategoryModel> updateCategory(@Path("id") long id, @Body CategoryRequest request);

    @DELETE("api/categories/{id}")
    Call<Void> deleteCategory(@Path("id") long id);
}

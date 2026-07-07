package com.itemregister.app.util;

public class FilterState {
    private static FilterState instance;

    public String nameFilter;
    public Long categoryIdFilter;
    public String categoryNameFilter;
    public String tagFilter;

    private FilterState() {}

    public static FilterState getInstance() {
        if (instance == null) instance = new FilterState();
        return instance;
    }

    public boolean isActive() {
        return (nameFilter != null && !nameFilter.isEmpty())
                || categoryIdFilter != null
                || (tagFilter != null && !tagFilter.isEmpty());
    }

    public void reset() {
        nameFilter = null;
        categoryIdFilter = null;
        categoryNameFilter = null;
        tagFilter = null;
    }
}

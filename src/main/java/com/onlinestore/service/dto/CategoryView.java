package com.onlinestore.service.dto;

import com.onlinestore.model.catalog.Category;
import com.onlinestore.model.shared.Id;

/**
 * Row of the category list.
 *
 * @param id   category identifier
 * @param name category name
 */
public record CategoryView(Id<Category> id, String name) {

    /**
     * Builds the view of a category.
     *
     * @param category the category
     * @return the view
     */
    public static CategoryView from(Category category) {
        return new CategoryView(category.getId(), category.getName());
    }
}

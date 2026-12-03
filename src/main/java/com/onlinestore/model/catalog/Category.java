package com.onlinestore.model.catalog;

import com.onlinestore.model.shared.Id;
import java.util.Objects;

/**
 * Product category. Products and filters refer to it by identifier; only active categories with
 * a name are shown (BR-23).
 */
public class Category {

    private final Id<Category> id;
    private final String name;
    private final boolean active;

    private Category(Id<Category> id, String name, boolean active) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = name == null ? "" : name.trim();
        this.active = active;
    }

    /**
     * Creates a category.
     *
     * @param id     identity
     * @param name   display name (may be blank, then the category is not displayable)
     * @param active whether the category is active
     * @return the category
     */
    public static Category create(Id<Category> id, String name, boolean active) {
        return new Category(id, name, active);
    }

    /**
     * Tells whether the category appears in category lists (BR-23).
     *
     * @return true if it is active and has a name
     */
    public boolean isDisplayable() {
        return active && !name.isBlank();
    }

    public Id<Category> getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }
}

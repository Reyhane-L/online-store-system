package com.onlinestore.repository;

import com.onlinestore.model.catalog.Category;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.NotFoundException;
import java.util.List;
import java.util.Optional;

/** Storage port for Category entities. */
public interface CategoryRepository {

    /** Stores a new entity or the new state of a known one. */
    void save(Category entity);

    /** Finds an entity by identifier. */
    Optional<Category> findById(Id<Category> id);

    /** Returns all entities in the order they were first saved. */
    List<Category> findAll();

    /**
     * Loads an entity that must exist.
     *
     * @throws NotFoundException if there is no entity with this identifier
     */
    default Category require(Id<Category> id) {
        return findById(id)
                .orElseThrow(() -> new NotFoundException("Category", String.valueOf(id)));
    }
}

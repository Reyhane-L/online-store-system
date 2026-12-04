package com.onlinestore.repository;

import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.NotFoundException;
import java.util.List;
import java.util.Optional;

/** Storage port for Product entities. */
public interface ProductRepository {

    /** Stores a new entity or the new state of a known one. */
    void save(Product entity);

    /** Finds an entity by identifier. */
    Optional<Product> findById(Id<Product> id);

    /** Returns all entities in the order they were first saved. */
    List<Product> findAll();

    /**
     * Loads an entity that must exist.
     *
     * @throws NotFoundException if there is no entity with this identifier
     */
    default Product require(Id<Product> id) {
        return findById(id)
                .orElseThrow(() -> new NotFoundException("Product", String.valueOf(id)));
    }
}

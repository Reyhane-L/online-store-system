package com.onlinestore.repository;

import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.NotFoundException;
import java.util.List;
import java.util.Optional;

/** Storage port for Order entities. */
public interface OrderRepository {

    /** Stores a new entity or the new state of a known one. */
    void save(Order entity);

    /** Finds an entity by identifier. */
    Optional<Order> findById(Id<Order> id);

    /** Returns all entities in the order they were first saved. */
    List<Order> findAll();

    /**
     * Loads an entity that must exist.
     *
     * @throws NotFoundException if there is no entity with this identifier
     */
    default Order require(Id<Order> id) {
        return findById(id)
                .orElseThrow(() -> new NotFoundException("Order", String.valueOf(id)));
    }
}

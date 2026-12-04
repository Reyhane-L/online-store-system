package com.onlinestore.repository.memory;

import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.shared.Id;
import com.onlinestore.repository.OrderRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Keeps Order entities in process memory. */
public class InMemoryOrderRepository implements OrderRepository {

    private final Map<Id<Order>, Order> entries = new LinkedHashMap<>();

    @Override
    public void save(Order entity) {
        entries.put(entity.getId(), entity);
    }

    @Override
    public Optional<Order> findById(Id<Order> id) {
        return Optional.ofNullable(entries.get(id));
    }

    @Override
    public List<Order> findAll() {
        return List.copyOf(entries.values());
    }
}

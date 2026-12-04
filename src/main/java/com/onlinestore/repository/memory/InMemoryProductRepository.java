package com.onlinestore.repository.memory;

import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.shared.Id;
import com.onlinestore.repository.ProductRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Keeps Product entities in process memory. */
public class InMemoryProductRepository implements ProductRepository {

    private final Map<Id<Product>, Product> entries = new LinkedHashMap<>();

    @Override
    public void save(Product entity) {
        entries.put(entity.getId(), entity);
    }

    @Override
    public Optional<Product> findById(Id<Product> id) {
        return Optional.ofNullable(entries.get(id));
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(entries.values());
    }
}

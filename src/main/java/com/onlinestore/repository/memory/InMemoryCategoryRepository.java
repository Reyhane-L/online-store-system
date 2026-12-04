package com.onlinestore.repository.memory;

import com.onlinestore.model.catalog.Category;
import com.onlinestore.model.shared.Id;
import com.onlinestore.repository.CategoryRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Keeps Category entities in process memory. */
public class InMemoryCategoryRepository implements CategoryRepository {

    private final Map<Id<Category>, Category> entries = new LinkedHashMap<>();

    @Override
    public void save(Category entity) {
        entries.put(entity.getId(), entity);
    }

    @Override
    public Optional<Category> findById(Id<Category> id) {
        return Optional.ofNullable(entries.get(id));
    }

    @Override
    public List<Category> findAll() {
        return List.copyOf(entries.values());
    }
}

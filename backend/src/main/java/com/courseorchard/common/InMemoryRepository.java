package com.courseorchard.common;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A Repository that keeps entities in a map in memory. Fast and simple; everything is
 * lost when the program stops (v0.5 adds saving to files on top of it).
 */
public abstract class InMemoryRepository<T extends BaseEntity> implements Repository<T> {

    protected final Map<Long, T> items = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public T save(T entity) {
        if (entity.isNew()) {
            entity.assignId(nextId++);
        }
        items.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public Optional<T> findById(long id) {
        return Optional.ofNullable(items.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }

    @Override
    public void deleteById(long id) {
        items.remove(id);
    }

    /** Puts back an entity that already has an id, for example one read from a file. */
    protected final void restore(T entity) {
        items.put(entity.getId(), entity);
        nextId = Math.max(nextId, entity.getId() + 1);
    }
}

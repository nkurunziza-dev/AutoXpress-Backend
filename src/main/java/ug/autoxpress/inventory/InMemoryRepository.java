package ug.autoxpress.inventory;

import ug.autoxpress.model.Identifiable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A Repository that keeps items in a Map in memory.
 * LinkedHashMap keeps insertion order, so findAll() is predictable.
 * One class works for Products, Customers, Sales... because it is generic.
 */
public class InMemoryRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID> {

    private final Map<ID, T> store = new LinkedHashMap<>();

    @Override
    public T save(T item) {
        store.put(item.id(), item);    // put() adds or replaces
        return item;
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(store.values());   // a copy, so callers cannot change our map
    }

    @Override
    public boolean deleteById(ID id) {
        return store.remove(id) != null;
    }

    @Override
    public long count() {
        return store.size();
    }
}

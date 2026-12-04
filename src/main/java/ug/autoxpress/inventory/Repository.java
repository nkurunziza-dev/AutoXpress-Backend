package ug.autoxpress.inventory;

import ug.autoxpress.model.Identifiable;

import java.util.List;
import java.util.Optional;

/**
 * DAY 3/4 - a GENERIC interface. T and ID are type parameters.
 * "T extends Identifiable<ID>" is a bounded type: T must have an id() method.
 *
 * On Day 7 Spring Data's JpaRepository<T, ID> will give us the same idea for a real database.
 */
public interface Repository<T extends Identifiable<ID>, ID> {

    T save(T item);

    Optional<T> findById(ID id);   // Optional: "maybe there is a value" - no more returning null

    List<T> findAll();

    boolean deleteById(ID id);

    long count();
}

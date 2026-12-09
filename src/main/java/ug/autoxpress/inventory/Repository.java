package ug.autoxpress.inventory;

import ug.autoxpress.model.Identifiable;

import java.util.List;
import java.util.Optional;

/**
 * Storage contract used by the Java business layer for product, sale, and clinic records.
 * This satisfies the interface seam of the assignment, but the current app plugs in
 * InMemoryRepository; it is not yet a SQL/JDBC-backed relational database.
 * T and ID are generic type parameters.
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

package ug.autoxpress.model;

/**
 * Anything that has an id of type ID. Used by the generic repository (Day 3/4).
 *
 * @param <ID> the type of the id, for example String or Long
 */
public interface Identifiable<ID> {
    ID id();
}

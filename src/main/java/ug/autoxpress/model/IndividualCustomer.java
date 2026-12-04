package ug.autoxpress.model;

/**
 * DAY 2 - a record (Java 16+): an immutable data carrier.
 * The compiler writes the constructor, accessors (id(), fullName(), phone()),
 * equals(), hashCode() and toString() for us.
 */
public record IndividualCustomer(String id, String fullName, String phone) implements Customer {

    // A "compact constructor" lets us validate the values.
    public IndividualCustomer {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("fullName is required");
        }
    }

    @Override
    public String displayName() {
        return fullName;
    }
}

package ug.autoxpress.model;

/**
 * DAY 3 - a sealed interface (Java 17+): ONLY the listed types may implement it.
 * AutoXpress sells to individuals and to organizations.
 */
public sealed interface Customer extends Identifiable<String>
        permits IndividualCustomer, OrganizationCustomer {

    String displayName();

    String phone();

    /** Only organizations may buy on deferred (credit) terms. */
    default boolean mayBuyOnCredit() {
        return false;
    }
}

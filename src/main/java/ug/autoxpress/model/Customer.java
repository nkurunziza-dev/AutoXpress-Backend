package ug.autoxpress.model;

/**
 * DAY 3 - a sealed interface (Java 17+): ONLY the listed types may implement it.
 * AutoXpress sells to individuals and to organizations.
 */
public sealed interface Customer extends Identifiable<String>
        permits IndividualCustomer, OrganizationCustomer {

    String displayName();

    String phone();

    /** Whether an organization has a configured credit limit for deferred sales. */
    default boolean mayBuyOnCredit() {
        return false;
    }
}

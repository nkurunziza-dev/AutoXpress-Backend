package ug.autoxpress.model;

import java.math.BigDecimal;

/** An organization (company, NGO, government body). It has a TIN and a credit limit. */
public record OrganizationCustomer(String id, String name, String tin, String phone,
                                   BigDecimal creditLimit) implements Customer {

    public OrganizationCustomer {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        if (creditLimit == null || creditLimit.signum() < 0) {
            throw new IllegalArgumentException("creditLimit cannot be negative");
        }
    }

    @Override
    public String displayName() {
        return name + " (TIN " + tin + ")";
    }

    @Override
    public boolean mayBuyOnCredit() {
        return creditLimit.signum() > 0;
    }
}

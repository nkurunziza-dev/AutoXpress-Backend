package ug.autoxpress.model;

import java.math.BigDecimal;

/** DAY 2 - an enum can carry data and behaviour. Standard tire clinic services and fees (UGX). */
public enum ClinicServiceType {
    PUNCTURE_REPAIR("Puncture repair", new BigDecimal("15000"), true),   // per tire
    WHEEL_BALANCING("Wheel balancing", new BigDecimal("20000"), true),   // per tire
    WHEEL_ALIGNMENT("Wheel alignment", new BigDecimal("50000"), false),  // per vehicle
    TIRE_ROTATION("Tire rotation", new BigDecimal("25000"), false);      // per vehicle

    private final String label;
    private final BigDecimal standardFee;
    private final boolean chargedPerTire;

    ClinicServiceType(String label, BigDecimal standardFee, boolean chargedPerTire) {
        this.label = label;
        this.standardFee = standardFee;
        this.chargedPerTire = chargedPerTire;
    }

    public String label() { return label; }
    public BigDecimal standardFee() { return standardFee; }
    public boolean chargedPerTire() { return chargedPerTire; }
}

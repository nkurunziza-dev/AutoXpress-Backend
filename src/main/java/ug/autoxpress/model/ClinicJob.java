package ug.autoxpress.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One digital tire-clinic book entry: vehicle, service, tire count, date, and fee. */
public record ClinicJob(Long id, String vehiclePlate, ClinicServiceType service,
                        int tireCount, LocalDate date) implements Identifiable<Long> {

    public ClinicJob {
        if (tireCount < 1 || tireCount > 6) {
            throw new IllegalArgumentException("tireCount must be between 1 and 6");
        }
    }

    public BigDecimal fee() {
        if (service.chargedPerTire()) {
            return service.standardFee().multiply(BigDecimal.valueOf(tireCount));
        }
        return service.standardFee();
    }
}

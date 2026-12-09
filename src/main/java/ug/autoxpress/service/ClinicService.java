package ug.autoxpress.service;

import ug.autoxpress.inventory.Repository;
import ug.autoxpress.model.ClinicJob;
import ug.autoxpress.model.ClinicServiceType;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Implements the tire-clinic book workflow: dated service records for a vehicle.
 * One job currently carries one service type and uses the in-memory repository.
 */
public class ClinicService {
    private final Repository<ClinicJob, Long> jobs;
    private final Clock clock;
    private final AtomicLong nextId = new AtomicLong(1);

    public ClinicService(Repository<ClinicJob, Long> jobs, Clock clock) {
        this.jobs = jobs;
        this.clock = clock;
    }

    public ClinicJob recordJob(String vehiclePlate, ClinicServiceType service, int tireCount) {
        if (vehiclePlate == null || vehiclePlate.isBlank()) {
            throw new IllegalArgumentException("Vehicle plate is required.");
        }
        ClinicJob job = new ClinicJob(nextId.getAndIncrement(), vehiclePlate.trim().toUpperCase(),
                service, tireCount, LocalDate.now(clock));
        return jobs.save(job);
    }

    public List<ClinicJob> listJobs() {
        return jobs.findAll();
    }
}

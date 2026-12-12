package ug.autoxpress.service;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ug.autoxpress.repository.ClinicJobRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class DatabaseClinicService {
    private final ClinicJobRepository jobs;

    public DatabaseClinicService(ClinicJobRepository jobs) { this.jobs = jobs; }

    public List<ClinicJobRepository.ClinicJobView> list() { return jobs.findAll(); }
    public List<ClinicJobRepository.ClinicServiceView> services() { return jobs.findServices(); }

    @Transactional
    public ClinicJobRepository.ClinicJobView create(ClinicJobRequest request) {
        CleanJob job = clean(request);
        BigDecimal fee = fee(job.serviceId(), job.tireCount());
        long id = jobs.insert(job.plate(), job.serviceId(), job.tireCount(), job.date(), fee);
        return jobs.findById(id);
    }

    @Transactional
    public ClinicJobRepository.ClinicJobView update(long id, ClinicJobRequest request) {
        CleanJob job = clean(request);
        BigDecimal fee = fee(job.serviceId(), job.tireCount());
        jobs.update(id, job.plate(), job.serviceId(), job.tireCount(), job.date(), fee);
        return jobs.findById(id);
    }

    @Transactional
    public void delete(long id) { jobs.delete(id); }

    private BigDecimal fee(int serviceId, int tireCount) {
        try {
            ClinicJobRepository.ServicePrice service = jobs.findService(serviceId);
            return service.perTire() ? service.fee().multiply(BigDecimal.valueOf(tireCount)) : service.fee();
        } catch (EmptyResultDataAccessException e) {
            throw new IllegalArgumentException("Clinic service was not found: " + serviceId);
        }
    }

    private CleanJob clean(ClinicJobRequest request) {
        if (request == null || request.vehiclePlate() == null || request.vehiclePlate().isBlank())
            throw new IllegalArgumentException("Vehicle plate is required.");
        if (request.serviceId() == null || request.serviceId() < 1)
            throw new IllegalArgumentException("Choose a clinic service.");
        if (request.tireCount() == null || request.tireCount() < 1 || request.tireCount() > 6)
            throw new IllegalArgumentException("Tire count must be from 1 to 6.");
        return new CleanJob(request.vehiclePlate().trim().toUpperCase(), request.serviceId(),
                request.tireCount(), request.jobDate() == null ? LocalDate.now() : request.jobDate());
    }

    public record ClinicJobRequest(String vehiclePlate, Integer serviceId, Integer tireCount, LocalDate jobDate) {}
    private record CleanJob(String plate, int serviceId, int tireCount, LocalDate date) {}
}

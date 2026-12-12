package ug.autoxpress.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ug.autoxpress.repository.ClinicJobRepository;
import ug.autoxpress.service.DatabaseClinicService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clinic/jobs")
public class ClinicJobsController {
    private final DatabaseClinicService jobs;

    public ClinicJobsController(DatabaseClinicService jobs) { this.jobs = jobs; }

    @GetMapping
    public List<ClinicJobRepository.ClinicJobView> list() { return jobs.list(); }

    @GetMapping("/services")
    public List<ClinicJobRepository.ClinicServiceView> services() { return jobs.services(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClinicJobRepository.ClinicJobView create(@RequestBody DatabaseClinicService.ClinicJobRequest request) {
        return jobs.create(request);
    }

    @PutMapping("/{jobId}")
    public ClinicJobRepository.ClinicJobView update(@PathVariable long jobId,
                                                    @RequestBody DatabaseClinicService.ClinicJobRequest request) {
        return jobs.update(jobId, request);
    }

    @DeleteMapping("/{jobId}")
    public Map<String, String> delete(@PathVariable long jobId) {
        jobs.delete(jobId);
        return Map.of("message", "Clinic job deleted.");
    }
}

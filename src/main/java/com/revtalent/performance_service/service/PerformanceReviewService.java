package com.revtalent.performance_service.service;

import com.revtalent.performance_service.dto.EmployeeDTO;
import com.revtalent.performance_service.feign.EmployeeClient;
import com.revtalent.performance_service.model.PerformanceReview;
import com.revtalent.performance_service.repository.PerformanceReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.OptionalDouble;

@Service
@RequiredArgsConstructor
public class PerformanceReviewService {

    private final PerformanceReviewRepository repository;
    private final EmployeeClient employeeClient;

    public PerformanceReview create(PerformanceReview review) {
        // Fetch employee name from employee-service
        EmployeeDTO employee = employeeClient.getEmployeeById(review.getEmployeeId());
        review.setEmployeeName(employee.getName());

        // Fetch reviewer name from employee-service
        EmployeeDTO reviewer = employeeClient.getEmployeeById(review.getReviewerId());
        review.setReviewerName(reviewer.getName());

        review.setOverallRating(computeAverage(review));
        review.setStatus(review.getStatus() != null ? review.getStatus() : "SUBMITTED");
        review.setCreatedAt(LocalDateTime.now());
        review.setUpdatedAt(LocalDateTime.now());
        return repository.save(review);
    }

    public PerformanceReview update(String id, PerformanceReview updated) {
        PerformanceReview existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found: " + id));
        
        if (updated.getTechnicalSkills() != null) existing.setTechnicalSkills(updated.getTechnicalSkills());
        if (updated.getCommunication() != null) existing.setCommunication(updated.getCommunication());
        if (updated.getTeamwork() != null) existing.setTeamwork(updated.getTeamwork());
        if (updated.getProblemSolving() != null) existing.setProblemSolving(updated.getProblemSolving());
        if (updated.getLeadership() != null) existing.setLeadership(updated.getLeadership());
        if (updated.getPunctuality() != null) existing.setPunctuality(updated.getPunctuality());
        if (updated.getManagerComments() != null) existing.setManagerComments(updated.getManagerComments());
        if (updated.getStatus() != null) existing.setStatus(updated.getStatus());
        
        existing.setUpdatedAt(LocalDateTime.now());
        existing.setOverallRating(computeAverage(existing));
        return repository.save(existing);
    }

    public List<PerformanceReview> getByEmployee(Long employeeId) {
        return repository.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    public List<PerformanceReview> getByReviewer(Long reviewerId) {
        return repository.findByReviewerIdOrderByCreatedAtDesc(reviewerId);
    }

    public PerformanceReview acknowledge(String id) {
        PerformanceReview review = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found: " + id));
        review.setStatus("ACKNOWLEDGED");
        review.setUpdatedAt(LocalDateTime.now());
        return repository.save(review);
    }

    private double computeAverage(PerformanceReview r) {
        int[] scores = {
                r.getTechnicalSkills() != null ? r.getTechnicalSkills() : 0,
                r.getCommunication()   != null ? r.getCommunication()   : 0,
                r.getTeamwork()        != null ? r.getTeamwork()        : 0,
                r.getProblemSolving()  != null ? r.getProblemSolving()  : 0,
                r.getLeadership()      != null ? r.getLeadership()      : 0,
                r.getPunctuality()     != null ? r.getPunctuality()     : 0,
        };
        OptionalDouble avg = Arrays.stream(scores)
                .filter(s -> s > 0).average();
        return avg.isPresent() ? Math.round(avg.getAsDouble() * 10.0) / 10.0 : 0.0;
    }
}
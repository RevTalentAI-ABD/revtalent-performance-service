package com.revtalent.performance_service.service;

import com.revtalent.performance_service.feign.EmployeeClient;
import com.revtalent.performance_service.dto.EmployeeDTO;
import com.revtalent.performance_service.repository.PerformanceReviewRepository;
import com.revtalent.performance_service.model.PerformanceReview;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service("authService")
@RequiredArgsConstructor
public class AuthService {
    private final EmployeeClient employeeClient;
    private final PerformanceReviewRepository repository;

    public boolean isEmployee(String username, Long employeeId) {
        try {
            EmployeeDTO employee = employeeClient.getEmployeeByUsername(username);
            return employee != null && employee.getId().equals(employeeId);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isReviewer(String username, Long reviewerId) {
        try {
            EmployeeDTO employee = employeeClient.getEmployeeByUsername(username);
            return employee != null && employee.getId().equals(reviewerId);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean canAcknowledge(String username, String reviewId) {
        try {
            Optional<PerformanceReview> review = repository.findById(reviewId);
            if (review.isEmpty()) return false;
            return isEmployee(username, review.get().getEmployeeId());
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean canUpdateOrView(String username, String reviewId) {
        try {
            Optional<PerformanceReview> review = repository.findById(reviewId);
            if (review.isEmpty()) return false;
            return isReviewer(username, review.get().getReviewerId());
        } catch (Exception e) {
            return false;
        }
    }
}

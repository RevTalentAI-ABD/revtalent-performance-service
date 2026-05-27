package com.revtalent.performance_service.controller;

import com.revtalent.performance_service.model.PerformanceReview;
import com.revtalent.performance_service.service.PerformanceReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/performance")
@RequiredArgsConstructor
public class PerformanceReviewController {

    private final PerformanceReviewService service;

    @PreAuthorize("hasRole('HR_ADMIN') or hasRole('MANAGER')")
    @PostMapping
    public ResponseEntity<PerformanceReview> create(@RequestBody PerformanceReview review) {
        return ResponseEntity.ok(service.create(review));
    }

    @PreAuthorize("hasRole('HR_ADMIN') or (hasRole('MANAGER') and @authService.canUpdateOrView(authentication.name, #id))")
    @PutMapping("/{id}")
    public ResponseEntity<PerformanceReview> update(
            @PathVariable String id,
            @RequestBody PerformanceReview review) {
        return ResponseEntity.ok(service.update(id, review));
    }

    @PreAuthorize("hasRole('HR_ADMIN') or hasRole('MANAGER') or @authService.isEmployee(authentication.name, #employeeId)")
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<PerformanceReview>> getByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(service.getByEmployee(employeeId));
    }

    @PreAuthorize("hasRole('HR_ADMIN') or (hasRole('MANAGER') and @authService.isReviewer(authentication.name, #reviewerId))")
    @GetMapping("/reviewer/{reviewerId}")
    public ResponseEntity<List<PerformanceReview>> getByReviewer(@PathVariable Long reviewerId) {
        return ResponseEntity.ok(service.getByReviewer(reviewerId));
    }

    @PreAuthorize("hasRole('HR_ADMIN') or @authService.canAcknowledge(authentication.name, #id)")
    @PutMapping("/{id}/acknowledge")
    public ResponseEntity<PerformanceReview> acknowledge(@PathVariable String id) {
        return ResponseEntity.ok(service.acknowledge(id));
    }
}

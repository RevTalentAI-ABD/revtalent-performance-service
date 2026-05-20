package com.revtalent.performance_service.repository;

import com.revtalent.performance_service.model.PerformanceReview;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PerformanceReviewRepository extends MongoRepository<PerformanceReview, String> {
    List<PerformanceReview> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);
    List<PerformanceReview> findByReviewerIdOrderByCreatedAtDesc(Long reviewerId);
    List<PerformanceReview> findByEmployeeId(Long employeeId);
}

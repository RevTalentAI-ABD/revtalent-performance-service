package com.revtalent.performance_service.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "performance_reviews")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PerformanceReview {

    @Id
    private String id;

    private Long employeeId;
    private String employeeName;
    private Long reviewerId;
    private String reviewerName;

    private String cycle;
    private String reviewPeriod;

    private Integer technicalSkills;
    private Integer communication;
    private Integer teamwork;
    private Integer problemSolving;
    private Integer leadership;
    private Integer punctuality;
    private Double overallRating;

    private String strengths;
    private String improvements;
    private String goals;
    private String managerComments;

    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
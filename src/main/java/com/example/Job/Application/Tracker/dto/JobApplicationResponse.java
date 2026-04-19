package com.example.Job.Application.Tracker.dto;

import com.example.Job.Application.Tracker.enums.ApplicationStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Data
@Builder
public class JobApplicationResponse {

    private Long id;
    private String companyName;
    private String jobTitle;
    private String jobLocation;
    private LocalDate applyDate;
    private ApplicationStatus status;
    private String notes;
    private String jobUrl;
    private BigDecimal salaryOffered;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

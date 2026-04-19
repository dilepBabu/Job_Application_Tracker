package com.example.Job.Application.Tracker.dto;


import com.example.Job.Application.Tracker.enums.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class JobApplicationRequest {


    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    private String jobLocation;

    @NotNull(message = "Apply date is required")
    private LocalDate applyDate;

    private ApplicationStatus status = ApplicationStatus.APPLIED;

    private String notes;

    private String jobUrl;

    private BigDecimal salaryOffered;
}

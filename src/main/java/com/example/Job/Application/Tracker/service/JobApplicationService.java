package com.example.Job.Application.Tracker.service;


import com.example.Job.Application.Tracker.dto.JobApplicationRequest;
import com.example.Job.Application.Tracker.dto.JobApplicationResponse;
import com.example.Job.Application.Tracker.entity.JobApplication;
import com.example.Job.Application.Tracker.entity.User;
import com.example.Job.Application.Tracker.enums.ApplicationStatus;
import com.example.Job.Application.Tracker.exception.ResourceNotFoundExceptions;
import com.example.Job.Application.Tracker.exception.UnauthorizedException;
import com.example.Job.Application.Tracker.repository.JobApplicationRepository;
import com.example.Job.Application.Tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class JobApplicationService {

    @Autowired
    private final JobApplicationRepository repo;
    @Autowired
    private final UserRepository userRepository;

        private User getCurrentUser()
        {
            String email= SecurityContextHolder.getContext().getAuthentication().getName();

            return userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundExceptions
                    ("Logged in user not found"));
        }

    private JobApplicationResponse toResponse(
            JobApplication app) {
        return JobApplicationResponse.builder()
                .id(app.getId())
                .companyName(app.getCompanyName())
                .jobTitle(app.getJobTitle())
                .jobLocation(app.getJobLocation())
                .applyDate(app.getApplyDate())
                .status(app.getStatus())
                .notes(app.getNotes())
                .jobUrl(app.getJobUrl())
                .salaryOffered(app.getSalaryOffered())
                .createdAt(app.getCreatedAt())
                .updatedAt(app.getUpdatedAt())
                .build();
    }
    private void  verifyOwnership(JobApplication jobApplication,User currUser)
    {
        if(!jobApplication.getUser().getId().equals(currUser.getId()))
            throw new UnauthorizedException(
                    "You don't have permission " +
                            "to access this application");
    }

    //Create
    @Transactional
    public JobApplicationResponse createApplication(JobApplicationRequest request)
    {
        User currUser=getCurrentUser();

        JobApplication application=JobApplication.builder()
                .companyName(request.getCompanyName())
                .jobTitle(request.getJobTitle())
                .jobLocation(request.getJobLocation())
                .applyDate(request.getApplyDate())
                .status(request.getStatus() != null
                        ? request.getStatus()
                        : ApplicationStatus.APPLIED)
                .notes(request.getNotes())
                .jobUrl(request.getJobUrl())
                .salaryOffered(request.getSalaryOffered())
                .user(currUser)
                .build();

        JobApplication saved=repo.save(application);
        return toResponse(saved);
    }

    public Page<JobApplicationResponse> getAllApplications(int pageno, int size , String sortBy)
    {
        User currUser=getCurrentUser();

        String validate=isValidateSortBy(sortBy)?sortBy:"createdAt";

        Pageable pageable= PageRequest.of(pageno,size, Sort.by(validate).descending());

        return repo.findByUserId(currUser.getId(),pageable).map(this::toResponse);
    }


    public JobApplicationResponse getJobApplicationById(Long id)
    {
        User currUser=getCurrentUser();

        JobApplication app = repo
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundExceptions(
                                "Application not found: " + id));
        verifyOwnership(app,currUser);
        return toResponse(app);
    }

    @Transactional
    public JobApplicationResponse updateApplication(Long id,JobApplicationRequest request)
    {
        User currUser=getCurrentUser();

        JobApplication app = repo
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundExceptions(
                                "Application not found: " + id));

        // Security: only owner can update
        verifyOwnership(app, currUser);

        app.setCompanyName(request.getCompanyName());
        app.setJobTitle(request.getJobTitle());
        app.setJobLocation(request.getJobLocation());
        app.setApplyDate(request.getApplyDate());
        app.setStatus(request.getStatus());
        app.setNotes(request.getNotes());
        app.setJobUrl(request.getJobUrl());
        app.setSalaryOffered(request.getSalaryOffered());


        return toResponse(app);
    }

    @Transactional
    public String deleteApplication(Long id) {

        User currentUser = getCurrentUser();

        JobApplication app = repo
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundExceptions(
                                "Application not found: " + id));

        verifyOwnership(app, currentUser);

        repo.delete(app);
        return "Application deleted successfully";
    }


    public Page<JobApplicationResponse> searchByKeyword(String kw,int pgno,int size)
    {
        User currUser=getCurrentUser();
        String cleankw=kw.trim();
        if(cleankw.isEmpty())
        {
            return getAllApplications(pgno, size, "createdAt");
        }

        Pageable pageable=PageRequest.of(pgno,size,Sort.by("createdAt").descending());
        return repo.findByCompanyNameandKeyword(currUser.getId(),cleankw,pageable).map(this::toResponse);
    }

    public Page<JobApplicationResponse> filterByStatus(ApplicationStatus status,int pgno,int size)
    {
        User currUser=getCurrentUser();

        Pageable pageable=PageRequest.of(pgno,size,Sort.by("createdAt").descending());

        return repo.findByUserIdAndStatus(currUser.getId(),status,pageable).map(this::toResponse);
    }


    public Map<String,Long> getDashBoardStats()
    {
        User currUser=getCurrentUser();
        Long uderId= getCurrentUser().getId();

        Map<String,Long> stats=new HashMap<>();

        for(ApplicationStatus status:ApplicationStatus.values())
        {
            stats.put(status.name(),repo.countByUserIdAndStatus(uderId,status));

        }
        stats.put("Total ",repo.countByUserId(uderId));
        return stats;
    }

    public Boolean isValidateSortBy(String field)
    {
        return field.equals("createdAt") ||
                field.equals("applyDate") ||
                field.equals("companyName") ||
                field.equals("status");

    }

}

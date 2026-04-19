package com.example.Job.Application.Tracker.controller;


import com.example.Job.Application.Tracker.dto.JobApplicationRequest;
import com.example.Job.Application.Tracker.dto.JobApplicationResponse;
import com.example.Job.Application.Tracker.entity.JobApplication;
import com.example.Job.Application.Tracker.enums.ApplicationStatus;
import com.example.Job.Application.Tracker.service.JobApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class JobApplicationController {

    @Autowired
    private final JobApplicationService service;


    @PostMapping
    public ResponseEntity<JobApplicationResponse> create(@Valid
                                                         @RequestBody
                                                         JobApplicationRequest request)
    {
            JobApplicationResponse response=service.createApplication(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<JobApplicationResponse>> getAll(@RequestParam (defaultValue = "0") int pageno,
                                                               @RequestParam(defaultValue = "10") int size,
                                                               @RequestParam (defaultValue = "createdAt") String sortBy
                                                               )
    {
        return ResponseEntity.ok(service.getAllApplications(pageno, size, sortBy));
    }


    @GetMapping("/{Id}")
    public ResponseEntity<JobApplicationResponse> getById(@PathVariable Long Id)
    {
        return ResponseEntity.ok(service.getJobApplicationById(Id));
    }

    @PutMapping("{id}")
    public ResponseEntity<JobApplicationResponse>update(@PathVariable Long id, @Valid @RequestBody JobApplicationRequest jobApplicationRequest)
    {
        return ResponseEntity.ok(service.updateApplication(id,jobApplicationRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(
            @PathVariable Long id) {

        service.deleteApplication(id);
        // 204 No Content — deleted, nothing to return
        return ResponseEntity
                .noContent()
                .build();
    }
    @GetMapping("/search")
    public ResponseEntity<Page<JobApplicationResponse>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                service.searchByKeyword(
                        keyword, page, size));
    }
    @GetMapping("/filter")
    public ResponseEntity<Page<JobApplicationResponse>> filter(
            @RequestParam ApplicationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                service.filterByStatus(
                        status, page, size));
    }
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Long>> dashboard() {

        return ResponseEntity.ok(
                service.getDashBoardStats());
    }

}

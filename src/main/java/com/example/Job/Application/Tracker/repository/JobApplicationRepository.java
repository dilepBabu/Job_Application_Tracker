package com.example.Job.Application.Tracker.repository;

import com.example.Job.Application.Tracker.entity.JobApplication;

import com.example.Job.Application.Tracker.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication,Long> {

    Page<JobApplication> findByUserId(Long userId, Pageable pageable);

    Page<JobApplication> findByUserIdAndStatus(Long userId, ApplicationStatus status,Pageable pageable);

    long countByUserIdAndStatus(Long userId,
                                ApplicationStatus status);

    @Query("""
            select j from JobApplication j
            where j.user.id=:userId AND
             (
            Lower(j.companyName) LIKE Lower (CONCAT('%',:keyword,'%'))
            OR
            Lower(j.jobTitle) LIKE Lower (CONCAT('%',:keyword,'%')))
            """)
    Page<JobApplication> findByCompanyNameandKeyword(@Param("userId") Long userId,@Param("keyword") String keyword,Pageable pageable);

    long countByUserId(Long userId);


}

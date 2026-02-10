package com.example.jobportal.repository;

import com.example.jobportal.model.JobApplication;
import com.example.jobportal.model.JobPost;
import com.example.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    // To check if a seeker already applied for a specific job
    boolean existsBySeekerAndJob(User seeker, JobPost job);
    // To get all applications of a seeker for dashboard
    List<JobApplication> findBySeeker(User seeker);
    List<JobApplication> findByJob(JobPost job);
}
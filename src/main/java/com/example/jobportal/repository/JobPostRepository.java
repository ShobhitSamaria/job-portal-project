package com.example.jobportal.repository;

import com.example.jobportal.model.JobPost;
import com.example.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobPostRepository extends JpaRepository<JobPost, Long> {
    // Custom method to find jobs by recruiter object
    List<JobPost> findByRecruiter(User recruiter);
    List<JobPost> findByRequiredSkillsContainingIgnoreCase(String skill);
    List<JobPost> findByMinExperience(String experience);
}
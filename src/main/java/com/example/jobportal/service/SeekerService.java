package com.example.jobportal.service;

import com.example.jobportal.model.*;
import com.example.jobportal.repository.JobApplicationRepository;
import com.example.jobportal.repository.SeekerProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class for Job Seeker operations.
 * Handles Profile management and Job Application logic.
 */
@Service
public class SeekerService {

    @Autowired
    private SeekerProfileRepository seekerProfileRepository;

    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    /**
     * Retrieves existing seeker profile or creates a default one.
     */
    public SeekerProfile getOrCreateProfile(User user) {
        return seekerProfileRepository.findByUser(user).orElseGet(() -> {
            SeekerProfile profile = new SeekerProfile();
            profile.setUser(user);
            return profile;
        });
    }

    /**
     * Updates seeker profile details and skills.
     */
    public void updateProfile(User user, SeekerProfile updatedProfile, String skills) {
        SeekerProfile existingProfile = getOrCreateProfile(user);
        existingProfile.setContactNumber(updatedProfile.getContactNumber());
        existingProfile.setExperienceYears(updatedProfile.getExperienceYears());
        existingProfile.setQualification(updatedProfile.getQualification());
        existingProfile.setSkills(skills);

        seekerProfileRepository.save(existingProfile);
    }

    /**
     * Logic to apply for a job with duplicate check.
     */
    public String applyForJob(User user, JobPost job) {
        if (job == null) return "error";

        boolean alreadyApplied = jobApplicationRepository.existsBySeekerAndJob(user, job);
        if (alreadyApplied) {
            return "already_applied";
        }

        JobApplication application = new JobApplication();
        application.setSeeker(user);
        application.setJob(job);
        jobApplicationRepository.save(application);
        return "success";
    }

    /**
     * Fetches IDs of all jobs the seeker has applied to.
     */
    public List<Long> getAppliedJobIds(User user) {
        // Step 1: Fetch all applications for this seeker from the database
        List<JobApplication> applications = jobApplicationRepository.findBySeeker(user);

        // Step 2: Create a new empty list to store only Job IDs
        List<Long> appliedJobIds = new ArrayList<Long>();

        // Step 3: Use a simple for-each loop to iterate through applications
        // This is much easier to explain in a Viva than Stream API
        for (JobApplication app : applications) {
            // Extract the ID of the job from the application object
            Long jobId = app.getJob().getId();

            // Add the ID to our result list
            appliedJobIds.add(jobId);
        }

        // Step 4: Return the final list of IDs
        return appliedJobIds;
    }

    /**
     * Fetches all job applications for a specific seeker.
     */
    public List<JobApplication> getSeekerApplications(User user) {
        return jobApplicationRepository.findBySeeker(user);
    }
}
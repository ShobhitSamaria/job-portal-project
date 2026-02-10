package com.example.jobportal.service;

import com.example.jobportal.model.*;
import com.example.jobportal.repository.JobApplicationRepository;
import com.example.jobportal.repository.JobPostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

/**
 * Service class to handle all Job-related business logic.
 * This class is used by both Recruiter and Seeker Controllers.
 */
@Service
public class JobService {

    @Autowired
    private JobPostRepository jobPostRepository;

    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    @Autowired
    private RecommendationService recommendationService;

    /**
     * Fetch all available jobs in the system.
     * Used by Seeker to browse jobs.
     */
    public List<JobPost> getAllJobs() {
        return jobPostRepository.findAll();
    }

    /**
     * Find a specific job by its ID.
     * Returns null if not found.
     */
    public JobPost getJobById(Long id) {
        return jobPostRepository.findById(id).orElse(null);
    }

    /**
     * Fetch all jobs posted by a specific recruiter.
     */
    public List<JobPost> getJobsByRecruiter(User recruiter) {
        return jobPostRepository.findByRecruiter(recruiter);
    }

    /**
     * Delete a job only if it belongs to the logged-in recruiter.
     */
    public void deleteJobById(Long jobId, Long recruiterId) {
        JobPost job = jobPostRepository.findById(jobId).orElse(null);
        if (job != null && job.getRecruiter().getId().equals(recruiterId)) {
            jobPostRepository.delete(job);
        }
    }

    /**
     * Fetch applicants for a job and calculate match scores.
     */
    public List<Map<String, Object>> getApplicantsWithMatchScore(Long jobId) {
        // Step 1: Fetch job details using ID
        JobPost job = getJobById(jobId);
        if (job == null) {
            return new ArrayList<Map<String, Object>>();
        }

        // Step 2: Get all applications for this specific job
        List<JobApplication> applications = jobApplicationRepository.findByJob(job);
        List<Map<String, Object>> response = new ArrayList<Map<String, Object>>();

        // Step 3: Loop through each application and extract seeker details
        for (int i = 0; i < applications.size(); i++) {
            JobApplication app = applications.get(i);
            User seeker = app.getSeeker();
            SeekerProfile profile = seeker.getSeekerProfile();

            // Create a simple Map to store candidate info for the frontend
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("name", seeker.getFullName());
            map.put("email", seeker.getEmail());

            // Handling null profile cases safely
            if (profile != null && profile.getContactNumber() != null) {
                map.put("contact", profile.getContactNumber());
            } else {
                map.put("contact", "N/A");
            }

            // Step 4: Calculate the skill match score
            int match = 0;
            if (profile != null && profile.getSkills() != null) {
                match = recommendationService.calculateMatch(profile.getSkills(), job.getRequiredSkills());
            }
            map.put("matchPercentage", match);

            // Add individual candidate map to the final list
            response.add(map);
        }

        // Step 5: Sort the list using a standard Comparator (Manual way)
        // This is easy to explain in Viva as "Manual Sorting using Comparator"
        Collections.sort(response, new Comparator<Map<String, Object>>() {
            @Override
            public int compare(Map<String, Object> a, Map<String, Object> b) {
                Integer matchA = (Integer) a.get("matchPercentage");
                Integer matchB = (Integer) b.get("matchPercentage");

                // Descending order: Higher percentage comes first
                return matchB.compareTo(matchA);
            }
        });

        return response;
    }
}
package com.example.jobportal.service;

import com.example.jobportal.model.JobPost;
import com.example.jobportal.model.RecruiterProfile;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.JobPostRepository;
import com.example.jobportal.repository.RecruiterProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service layer to manage Recruiter Profile and Related Operations.
 * This ensures that the business logic is decoupled from the web layer.
 */
@Service
public class RecruiterService {

    @Autowired
    private RecruiterProfileRepository recruiterProfileRepository;

    @Autowired
    private JobPostRepository jobPostRepository;

    /**
     * Retrieves the profile of a recruiter.
     * If no profile exists, it returns a new instance with default values.
     * This prevents NullPointerExceptions in the UI.
     */
    public RecruiterProfile getOrCreateProfile(User user) {
        return recruiterProfileRepository.findByUser(user).orElseGet(() -> {
            RecruiterProfile newProfile = new RecruiterProfile();
            newProfile.setUser(user);
            newProfile.setCompanyName("N/A"); // Default placeholder
            newProfile.setCompanyDescription("No description added yet.");
            return newProfile;
        });
    }

    /**
     * Updates or Saves the Recruiter's profile information.
     * @param user The currently logged-in user.
     * @param updatedProfile The data coming from the profile form.
     */
    public void updateProfile(User user, RecruiterProfile updatedProfile) {
        RecruiterProfile existingProfile = recruiterProfileRepository.findByUser(user)
                .orElse(new RecruiterProfile());

        // Mapping fields from the updated object to the managed entity
        existingProfile.setUser(user);
        existingProfile.setCompanyName(updatedProfile.getCompanyName());
        existingProfile.setCompanyWebsite(updatedProfile.getCompanyWebsite());
        existingProfile.setCompanyDescription(updatedProfile.getCompanyDescription());

        recruiterProfileRepository.save(existingProfile);
    }

    /**
     * Method to handle the saving of a new Job Post.
     * Links the job to the recruiter who is currently logged in.
     */
    public void postNewJob(User user, JobPost job) {
        job.setRecruiter(user);
        jobPostRepository.save(job);
    }
}
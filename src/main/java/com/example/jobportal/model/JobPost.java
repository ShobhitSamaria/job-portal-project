package com.example.jobportal.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity representing a Job Advertisement posted by a recruiter.
 */
@Entity
@Table(name = "job_posts")
public class JobPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Linking job to the User who posted it (Employer)
    @ManyToOne
    @JoinColumn(name = "recruiter_id", referencedColumnName = "id")
    private User recruiter;

    @Column(nullable = false)
    private String jobTitle; // Title of the job (e.g., Java Developer)

    @Column(columnDefinition = "TEXT")
    private String jobDescription; // Detailed job responsibilities

    private String minExperience; // Stored as String (e.g., "1-2 Years")

    private LocalDateTime postedDate; // Timestamp of the job post

    @Column(columnDefinition = "TEXT")
    private String requiredSkills; // Comma-separated skills for matching

    // Change this line in your JobPost.java
    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<JobApplication> applications;

    // Sets the current date automatically before saving to database
    @PrePersist
    protected void onCreate() {
        this.postedDate = LocalDateTime.now();
    }

    // Helper method to display company name in the UI
    public String getCompanyName() {
        if (this.recruiter != null && this.recruiter.getRecruiterProfile() != null) {
            return this.recruiter.getRecruiterProfile().getCompanyName();
        }
        return "N/A";
    }

    public List<JobApplication> getApplications() {
        return applications;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getRecruiter() { return recruiter; }
    public void setRecruiter(User recruiter) { this.recruiter = recruiter; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public String getMinExperience() { return minExperience; }
    public void setMinExperience(String minExperience) { this.minExperience = minExperience; }
    public LocalDateTime getPostedDate() { return postedDate; }
    public void setPostedDate(LocalDateTime postedDate) { this.postedDate = postedDate; }
    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills; }
}
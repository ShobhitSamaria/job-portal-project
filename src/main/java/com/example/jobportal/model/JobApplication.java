package com.example.jobportal.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity to track which seeker applied to which job.
 */
@Entity
@Table(name = "job_applications")
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "seeker_id")
    private User seeker; // The job seeker who applied

    @ManyToOne
    @JoinColumn(name = "job_id")
    private JobPost job; // The job they applied for

    private LocalDateTime appliedDate; // Date of application

    private String status; // Status tracker: Pending, Shortlisted, etc.

    @PrePersist
    protected void onCreate() {
        this.appliedDate = LocalDateTime.now();
        this.status = "Pending"; // Default status upon application
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getSeeker() { return seeker; }
    public void setSeeker(User seeker) { this.seeker = seeker; }
    public JobPost getJob() { return job; }
    public void setJob(JobPost job) { this.job = job; }
    public LocalDateTime getAppliedDate() { return appliedDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
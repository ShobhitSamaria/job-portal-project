package com.example.jobportal.model;

import jakarta.persistence.*;

/**
 * Entity representing a User in the system.
 * This class handles login credentials and user roles.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Primary key: Unique ID for each user

    @Column(nullable = false)
    private String fullName; // Stores the full name of Seeker or Recruiter

    @Column(unique = true, nullable = false)
    private String email; // Login credential (Unique across the database)

    @Column(nullable = false)
    private String password; // User password (stored as plain text for this project)

    @Column(nullable = false)
    private String role; // Role-based access: 'jobseeker' or 'employer'

    // Relationship: One user can have one Recruiter profile
    @OneToOne(mappedBy = "user")
    private RecruiterProfile recruiterProfile;

    // Relationship: One user can have one Seeker profile
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private SeekerProfile seekerProfile;

    // Standard Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public RecruiterProfile getRecruiterProfile() { return recruiterProfile; }
    public void setRecruiterProfile(RecruiterProfile recruiterProfile) { this.recruiterProfile = recruiterProfile; }
    public SeekerProfile getSeekerProfile() { return seekerProfile; }
    public void setSeekerProfile(SeekerProfile seekerProfile) { this.seekerProfile = seekerProfile; }
}
package com.example.jobportal.model;

import jakarta.persistence.*;

@Entity
@Table(name = "seeker_profiles")
public class SeekerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne // One user has one profile
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    private String contactNumber;

    @Column(columnDefinition = "TEXT")
    private String skills; // Stored as "Java, Python, SQL" for matching

    private String experienceYears; // e.g., "2 Years"

    private String qualification; // e.g., "B.Tech", "MCA"

    //Standard Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public String getExperienceYears() { return experienceYears; }
    public void setExperienceYears(String experienceYears) { this.experienceYears = experienceYears; }
    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
}
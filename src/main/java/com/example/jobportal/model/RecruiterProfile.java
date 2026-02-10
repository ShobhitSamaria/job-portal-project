package com.example.jobportal.model;

import jakarta.persistence.*;

@Entity
@Table(name = "recruiter_profiles")
public class RecruiterProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne // Each profile is linked to one User account
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    private String companyName; // Name of the hiring company

    private String companyWebsite; // Official website link

    @Column(columnDefinition = "TEXT")
    private String companyDescription; // Brief about the company

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanyWebsite() { return companyWebsite; }
    public void setCompanyWebsite(String companyWebsite) { this.companyWebsite = companyWebsite; }

    public String getCompanyDescription() { return companyDescription; }
    public void setCompanyDescription(String companyDescription) { this.companyDescription = companyDescription; }
    // Standard Getters and Setters

    public void setUser(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }
}
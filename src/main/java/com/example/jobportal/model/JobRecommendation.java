package com.example.jobportal.model;

/**
 * A simple helper class to hold recommendation results.
 * Not stored in Database.
 */
public class JobRecommendation {
    private JobPost job; // The recommended job
    private int matchPercentage; // Calculated match score

    public JobRecommendation(JobPost job, int matchPercentage) {
        this.job = job;
        this.matchPercentage = matchPercentage;
    }

    // Getters
    public JobPost getJob() { return job; }
    public int getMatchPercentage() { return matchPercentage; }
}
package com.example.jobportal.service;

import com.example.jobportal.model.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class RecommendationService {

    /**
     * This method calculates the percentage of matching skills.
     * It uses simple loops and string arrays (Student-friendly way).
     */
    public int calculateMatch(String seekerSkills, String jobSkills) {
        // Step 1: Handle null cases
        if (seekerSkills == null || jobSkills == null || seekerSkills.isEmpty() || jobSkills.isEmpty()) {
            return 0;
        }

        // Step 2: Convert both strings to lower case and split into arrays
        // Split by comma so "Java, Spring" becomes ["java", "spring"]
        String[] sSkills = seekerSkills.toLowerCase().split(",");
        String[] jSkills = jobSkills.toLowerCase().split(",");

        int matchCount = 0;
        int totalRequired = jSkills.length;

        // Step 3: Simple Nested Loop to compare skills
        // For every skill required by the job, check if the seeker has it
        for (String jSkill : jSkills) {
            String requiredSkill = jSkill.trim(); // trim() removes extra spaces

            for (String sSkill : sSkills) {
                String seekerSkill = sSkill.trim();

                if (requiredSkill.equals(seekerSkill)) {
                    matchCount++;
                    break; // Found the match, move to next job skill
                }
            }
        }

        // Step 4: Calculate percentage
        if (totalRequired == 0) return 0;

        double result = ((double) matchCount / totalRequired) * 100;

        return (int) result;
    }
}
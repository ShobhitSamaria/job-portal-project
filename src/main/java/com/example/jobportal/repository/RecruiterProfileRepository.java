package com.example.jobportal.repository;

import com.example.jobportal.model.RecruiterProfile;
import com.example.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RecruiterProfileRepository extends JpaRepository<RecruiterProfile, Long> {
    // Find profile using the User object (Foreign Key logic)
    Optional<RecruiterProfile> findByUser(User user);
}
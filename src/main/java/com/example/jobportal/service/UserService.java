package com.example.jobportal.service;

import com.example.jobportal.model.User;
import com.example.jobportal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

/**
 * Service class to handle business logic related to Users.
 * This keeps the Controller clean and organized.
 */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Registers a new user after checking if the email is already in use.
     * @return true if registered successfully, false if email exists.
     */
    public boolean registerUser(User user) {
        // Logic 2: Check if email already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return false; // Registration failed: Email already exists
        }
        userRepository.save(user);
        return true; // Registration successful
    }

    /**
     * Validates user credentials and handles login logic.
     * @return User object if credentials are valid, null otherwise.
     */
    public User login(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Logic 1: Proper Password Comparison
            if (user.getPassword().equals(password)) {
                return user; // Success
            }
        }
        return null; // Login failed: Incorrect email or password
    }
}
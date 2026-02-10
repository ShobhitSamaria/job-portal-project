package com.example.jobportal.repository;

import com.example.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
// JpaRepository gives us ready-made methods like save(), findAll(), delete()
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
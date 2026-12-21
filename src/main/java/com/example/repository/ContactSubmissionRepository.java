package com.example.repository;

import com.example.model.entity.ContactSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContactSubmissionRepository extends JpaRepository<ContactSubmission, Long> {
    List<ContactSubmission> findByEmail(String email);
    List<ContactSubmission> findByNameContainingIgnoreCase(String name);
}

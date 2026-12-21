package com.example.controller;

import com.example.model.entity.ContactSubmission;
import com.example.repository.ContactSubmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    @Autowired
    private ContactSubmissionRepository contactSubmissionRepository;

    @PostMapping("/submit")
    public ResponseEntity<Map<String, Object>> submitContactForm(@RequestBody Map<String, String> formData) {
        try {
            // Extract form data
            String name = formData.get("name");
            String email = formData.get("email");
            String subject = formData.get("subject");
            String message = formData.get("message");

            // Validation
            if (name == null || name.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Ad Soyad boş olamaz");
                return ResponseEntity.badRequest().body(error);
            }

            if (email == null || email.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "E-posta boş olamaz");
                return ResponseEntity.badRequest().body(error);
            }

            // Save to database
            ContactSubmission submission = new ContactSubmission(name, email, subject, message);
            contactSubmissionRepository.save(submission);

            // Log the submission
            System.out.println("Contact form submitted and saved to database:");
            System.out.println("Name: " + name);
            System.out.println("Email: " + email);
            System.out.println("Subject: " + subject);
            System.out.println("Message: " + message);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Mesajınız başarıyla gönderildi. En kısa sürede size dönüş yapacağız.");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Mesaj gönderilirken bir hata oluştu: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}

package com.tourism.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.tourism.entity.User;
import com.tourism.repository.UserRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173") // ✅ Allow React to talk to Java
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ✅ 1. CREATE USER (Sign Up)
    // Accessible by Everyone (Public)
    @PostMapping
    public User createUser(@Valid @RequestBody User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // Default role is USER, unless specified
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("ROLE_USER");
        }

        return userRepository.save(user);
    }

    // ✅ 2. GET ALL USERS (Admin Only)
    @GetMapping 
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ✅ 3. DELETE USER (Admin Only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        try {
            userRepository.deleteById(id);
            return ResponseEntity.ok("User deleted successfully");
        } catch (DataIntegrityViolationException e) {
            // 🚨 THIS CATCHES THE FOREIGN KEY ERROR
            return ResponseEntity.status(409) // 409 Conflict
                .body("❌ Cannot delete User: They have active bookings or data. Delete that data first.");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Server Error: " + e.getMessage());
        }
    }

    // ✅ 4. GET LOGGED-IN USER PROFILE (Crucial Fix!)
    // This allows the User Dashboard to know if you are a USER or ADMIN
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public Map<String, Object> myProfile(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("name", user.getName());
        map.put("email", user.getEmail());
        map.put("role", user.getRole()); // This is what the frontend needs!

        return map;
    }

    // ✅ TEST ENDPOINT
    @GetMapping("/test")
    public String test() {
        return "USER API WORKING";
    }
}
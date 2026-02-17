package com.tourism.controller;

import com.tourism.entity.Booking;
import com.tourism.entity.TourPackage;
import com.tourism.entity.User;
import com.tourism.repository.BookingRepository;
import com.tourism.repository.TourPackageRepository;
import com.tourism.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TourPackageRepository tourPackageRepository;

    // ✅ CREATE BOOKING (User sends { "packageId": 1 })
    @PostMapping
    public Booking createBooking(@RequestBody Map<String, Long> request, Authentication auth) {
        
        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long packageId = request.get("packageId");
        TourPackage tourPackage = tourPackageRepository.findById(packageId)
                .orElseThrow(() -> new RuntimeException("Package not found"));

        Booking booking = new Booking(user, tourPackage);
        return bookingRepository.save(booking);
    }

    // ✅ GET MY BOOKINGS
    @GetMapping("/my-bookings")
    public List<Booking> getMyBookings(Authentication auth) {
        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return bookingRepository.findByUser(user);
    }
}
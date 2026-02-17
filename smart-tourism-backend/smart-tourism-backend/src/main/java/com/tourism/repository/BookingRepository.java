package com.tourism.repository;

import com.tourism.entity.Booking;
import com.tourism.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    // Find all bookings for a specific user
    List<Booking> findByUser(User user);
}
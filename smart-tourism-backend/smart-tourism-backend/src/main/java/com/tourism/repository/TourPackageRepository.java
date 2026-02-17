package com.tourism.repository;

import com.tourism.entity.TourPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TourPackageRepository extends JpaRepository<TourPackage, Long> {
    
    // ✅ Custom Search Method
    // Finds packages where destination contains the keyword (e.g., "Del" finds "Delhi")
    List<TourPackage> findByDestinationContainingIgnoreCase(String destination);
}
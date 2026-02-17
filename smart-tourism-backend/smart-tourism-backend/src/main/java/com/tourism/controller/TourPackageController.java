package com.tourism.controller;

import com.tourism.entity.TourPackage;
import com.tourism.repository.TourPackageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile; // ✅ Import for File Upload

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/packages")
public class TourPackageController {

    @Autowired
    private TourPackageRepository tourPackageRepository;

    // ✅ GET ALL PACKAGES (Accessible by USER and ADMIN)
    @GetMapping
    public List<TourPackage> getAllPackages() {
        return tourPackageRepository.findAll();
    }

    // ✅ CREATE PACKAGE WITH IMAGE UPLOAD (Only ADMIN)
    // We changed @RequestBody to @RequestParam to handle Files + Text
    @PostMapping(consumes = { "multipart/form-data" })
    @PreAuthorize("hasRole('ADMIN')")
    public TourPackage createPackage(
            @RequestParam("image") MultipartFile image,
            @RequestParam("packageName") String packageName,
            @RequestParam("destination") String destination,
            @RequestParam("description") String description,
            @RequestParam("price") Double price,
            @RequestParam("duration") String duration
    ) throws IOException {
        
        // 1. Setup the upload directory
        String uploadDir = "./uploads";
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 2. Generate Unique Filename (e.g., "uuid_goa.jpg")
        String filename = UUID.randomUUID() + "_" + image.getOriginalFilename();
        Path filePath = uploadPath.resolve(filename);

        // 3. Save the file to the "uploads" folder
        Files.copy(image.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // 4. Create and Save the TourPackage Object
        TourPackage tourPackage = new TourPackage();
        tourPackage.setPackageName(packageName);
        tourPackage.setDestination(destination);
        tourPackage.setDescription(description);
        tourPackage.setPrice(price);
        tourPackage.setDuration(duration);
        
        // 5. Save the URL (This points to the WebConfig route we created)
        // Note: Change 'localhost:8080' if you deploy to a real server later
        tourPackage.setImageURL("http://localhost:8080/uploads/" + filename);

        return tourPackageRepository.save(tourPackage);
    }
    
    // ✅ SEARCH PACKAGES
    // URL: /api/packages/search?dest=Delhi
    @GetMapping("/search")
    public List<TourPackage> searchPackages(@RequestParam String dest) {
        return tourPackageRepository.findByDestinationContainingIgnoreCase(dest);
    }
}
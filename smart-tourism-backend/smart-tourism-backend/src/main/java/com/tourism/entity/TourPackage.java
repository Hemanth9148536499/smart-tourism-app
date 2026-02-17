package com.tourism.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tour_packages")
public class TourPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String packageName;

    @Column(nullable = false)
    private String destination;

    private String duration; // e.g., "3 Days, 2 Nights"
    
    @Column(nullable = false)
    private Double price;

    @Column(length = 1000) // Allow longer descriptions
    private String description;
    
    // ✅ NEW FIELD: Stores the link to the uploaded image
    private String imageURL; 

    // Constructors
    public TourPackage() {}

    public TourPackage(String packageName, String destination, String duration, Double price, String description, String imageURL) {
        this.packageName = packageName;
        this.destination = destination;
        this.duration = duration;
        this.price = price;
        this.description = description;
        this.imageURL = imageURL;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    // ✅ THIS FIXES YOUR ERROR
    public String getImageURL() { return imageURL; }
    public void setImageURL(String imageURL) { this.imageURL = imageURL; }
}
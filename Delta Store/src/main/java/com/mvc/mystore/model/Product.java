package com.mvc.mystore.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private double price;
    private int quantity;
    private String brand;

    @Column(length = 1000)
    private String description;

//    private String category;

    private LocalDate createdAt = LocalDate.now(); // default to current date

    private String createdBy;
    private String imageUrl;

    public Product() {}

    // Getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

//    public String getCategory() { return category; }
//    public void setCategory(String category) { this.category = category; }

    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    // Computed (transient) fields
    @Transient
    public double getDiscount() { // 10% discount on price
        return round(price * 0.10);
    }

    @Transient
    public double getTax() { // 18% tax on (price - discount)
        double discounted = price - getDiscount();
        return round(discounted * 0.18);
    }

    @Transient
    public double getNetAmount() { // (price - discount) + tax
        double discounted = price - getDiscount();
        return round(discounted + getTax());
    }

    @Transient
    public double getTotalPrice() {
        return round(price);
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}

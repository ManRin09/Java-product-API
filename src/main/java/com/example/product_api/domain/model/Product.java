package com.example.product_api.domain.model;

import com.example.product_api.domain.exception.InvalidProductDataException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Core domain entity representing a Product with encapsulated business invariants.
 */
public class Product {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String imageBlobName;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Product(
            Long id,
            String name,
            String description,
            BigDecimal price,
            Integer stock,
            String imageBlobName,
            Boolean active,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.imageBlobName = imageBlobName;
        this.active = active != null ? active : Boolean.TRUE;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        validate();
    }

    public Product(String name, String description, BigDecimal price, Integer stock, Boolean active) {
        this(null, name, description, price, stock, null, active, null, null);
    }

    /**
     * Validates core product business rules.
     */
    public void validate() {
        if (name == null || name.isBlank()) {
            throw new InvalidProductDataException("Product name is required and cannot be blank");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductDataException("Product price must be strictly greater than zero");
        }
        if (stock == null || stock < 0) {
            throw new InvalidProductDataException("Product stock cannot be negative");
        }
    }

    /**
     * Updates mutable product details while preserving id, createdAt, and imageBlobName.
     */
    public void updateDetails(String name, String description, BigDecimal price, Integer stock, Boolean active) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        if (active != null) {
            this.active = active;
        }
        this.updatedAt = LocalDateTime.now();
        validate();
    }

    public void assignImage(String imageBlobName) {
        this.imageBlobName = imageBlobName;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean hasImage() {
        return imageBlobName != null && !imageBlobName.isBlank();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getImageBlobName() {
        return imageBlobName;
    }

    public void setImageBlobName(String imageBlobName) {
        this.imageBlobName = imageBlobName;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active != null ? active : Boolean.TRUE;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

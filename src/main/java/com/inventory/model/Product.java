package com.inventory.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Table(name = "products")
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    @NotBlank(message = "Product code is mandatory")
    private String productCode;

    @NotBlank(message = "Product name is mandatory")
    private String name;

    private String description;

    @NotNull(message = "Price is mandatory")
    @PositiveOrZero(message = "Price must be positive or zero")
    private Double price;

    @NotNull(message = "Total stock is mandatory")
    @PositiveOrZero(message = "Total stock must be positive or zero")
    private Integer totalStock;

    @NotNull(message = "Available stock is mandatory")
    @PositiveOrZero(message = "Available stock must be positive or zero")
    private Integer availableStock;

    @NotNull(message = "Low stock threshold is mandatory")
    @PositiveOrZero(message = "Low stock threshold must be positive or zero")
    private Integer lowStockThreshold;

    public Product() {
    }

    public Product(String productCode, String name, String description, Double price, Integer totalStock, Integer availableStock, Integer lowStockThreshold) {
        this.productCode = productCode;
        this.name = name;
        this.description = description;
        this.price = price;
        this.totalStock = totalStock;
        this.availableStock = availableStock;
        this.lowStockThreshold = lowStockThreshold;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getTotalStock() { return totalStock; }
    public void setTotalStock(Integer totalStock) { this.totalStock = totalStock; }

    public Integer getAvailableStock() { return availableStock; }
    public void setAvailableStock(Integer availableStock) { this.availableStock = availableStock; }

    public Integer getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(Integer lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }
}

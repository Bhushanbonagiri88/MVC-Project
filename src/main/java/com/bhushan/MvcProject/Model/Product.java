package com.bhushan.MvcProject.Model;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Product {

    @Id
    private String id; // Custom ID e.g., Product001

    @NotBlank
    @Size(min = 2, max = 50)
    private String name;

    @NotBlank
    @Size(min = 2, max = 30)
    private String brand;

    @NotNull
    @DecimalMin("0.1")
    private Double price;

    @NotNull
    @Min(1)
    private Integer quantity;

    private String imageUrl;
    private String videoUrl;
    private String createdBy;
    private LocalDateTime createdAt;

    @OneToOne(mappedBy = "product", cascade = CascadeType.ALL)
    private ProductDetails details;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}

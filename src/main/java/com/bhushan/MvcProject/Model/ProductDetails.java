package com.bhushan.MvcProject.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class ProductDetails {

    @Id
    private String id;

    @OneToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private Double discountPercentage = 10.0; // Default 10%
    private Double discountPrice;
    private Double taxPercentage = 18.0;
    private Double taxAmount;
    private Double netAmount;
    private Double totalPrice;

    public void calculateAmounts(Double basePrice, Integer quantity) {
        if (basePrice == null || quantity == null || basePrice <= 0 || quantity <= 0) return;

        double discountAmt = (discountPercentage / 100) * basePrice;
        double discountedPrice = basePrice - discountAmt;
        double taxAmt = (taxPercentage / 100) * discountedPrice;
        double netAmt = discountedPrice + taxAmt;
        double total = netAmt * quantity;

        this.discountPrice = discountAmt;
        this.taxAmount = taxAmt;
        this.netAmount = netAmt;
        this.totalPrice = total;
    }
}

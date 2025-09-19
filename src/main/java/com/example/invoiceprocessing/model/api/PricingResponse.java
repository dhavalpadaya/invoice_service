package com.example.invoiceprocessing.model.api;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PricingResponse {
    private String productId;
    private double finalUnitPrice;
    private boolean discountApplied;
}

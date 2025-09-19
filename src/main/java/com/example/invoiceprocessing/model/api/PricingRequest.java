package com.example.invoiceprocessing.model.api;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PricingRequest {
    private String productId;
}

package com.example.invoiceprocessing.model.api;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TaxRequest {
    private String transactionId;
    private Double transactionAmount; //In read scenario this is not required
}

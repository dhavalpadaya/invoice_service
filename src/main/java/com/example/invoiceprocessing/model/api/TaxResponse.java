package com.example.invoiceprocessing.model.api;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TaxResponse {
    private String transactionId;
    private double taxRate;
    private double taxAmount;
}

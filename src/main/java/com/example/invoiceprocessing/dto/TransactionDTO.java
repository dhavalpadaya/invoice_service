package com.example.invoiceprocessing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionDTO {
    private String transactionId;
    private String customerId;
    private String productId;
    private int quantity;
    private double unitPrice;
    private double taxRate;
    private double taxAmount;
    private double total;
    private String currency;
    private String status;
}

package com.example.invoiceprocessing.dto;

import com.example.invoiceprocessing.enums.Currency;
import com.example.invoiceprocessing.enums.InvoiceStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceHeader {
    private String invoiceId;
    private String customerId;
    private Date invoiceDate;
    private Currency currency;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "#.##")
    private double totalAmount;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "#.##")
    private double totalTax;
    private int totalItems;
    private InvoiceStatus status;
}

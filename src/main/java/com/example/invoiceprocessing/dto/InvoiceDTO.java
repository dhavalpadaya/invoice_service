package com.example.invoiceprocessing.dto;

import com.example.invoiceprocessing.model.db.Invoice;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
public class InvoiceDTO {
    private InvoiceHeader invoiceHeader;
    private InvoiceDetails invoiceDetails;
}

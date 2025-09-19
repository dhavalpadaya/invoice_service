package com.example.invoiceprocessing.dto;

import com.example.invoiceprocessing.enums.ErrorCode;
import com.example.invoiceprocessing.enums.InvoiceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ErrorResponse {
    private String invoiceId;
    private InvoiceStatus status;
    private ErrorCode errorCode;
    private String errorMessage;
}

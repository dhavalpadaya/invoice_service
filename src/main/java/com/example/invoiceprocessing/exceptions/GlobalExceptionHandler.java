package com.example.invoiceprocessing.exceptions;

import com.example.invoiceprocessing.dto.ErrorResponse;
import com.example.invoiceprocessing.enums.ErrorCode;
import com.example.invoiceprocessing.enums.InvoiceStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ExternalAPIException.class)
    public ResponseEntity<ErrorResponse> handleExternalAPIException(ExternalAPIException ex) {
        return ResponseEntity.status(HttpStatus.FAILED_DEPENDENCY).body(ErrorResponse.builder()
                        .errorCode(ex.getErrorCode())
                        .status(InvoiceStatus.FAILED)
                        .errorMessage(ex.getMessage()).build()
                );
    }

    @ExceptionHandler(InvoiceGenerationException.class)
    public ResponseEntity<ErrorResponse> handleInvoiceGenerationException(InvoiceGenerationException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ErrorResponse.builder()
                .errorCode(ex.getErrorCode())
                .status(InvoiceStatus.FAILED)
                .errorMessage(ex.getMessage()).build()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        System.out.println(ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.builder()
                        .errorCode(ErrorCode.INTERNAL_SERVER_ERROR)
                        .status(InvoiceStatus.FAILED)
                        .errorMessage("Internal error occurred while generating invoice").build()
                );
    }
}
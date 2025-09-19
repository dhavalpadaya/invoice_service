package com.example.invoiceprocessing.exceptions;

import com.example.invoiceprocessing.enums.ErrorCode;
import lombok.Getter;

@Getter
public class InvoiceGenerationException extends RuntimeException{
    ErrorCode errorCode;
    public InvoiceGenerationException(ErrorCode errorCode, String message){
        super(message);
        this.errorCode = errorCode;
    }
}

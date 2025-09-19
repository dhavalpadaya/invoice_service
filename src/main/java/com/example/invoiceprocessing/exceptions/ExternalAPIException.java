package com.example.invoiceprocessing.exceptions;

import com.example.invoiceprocessing.enums.ErrorCode;
import lombok.Getter;

@Getter
public class ExternalAPIException extends RuntimeException{
    ErrorCode errorCode;
    public ExternalAPIException(ErrorCode errorCode, String message){
        super(message);
        this.errorCode = errorCode;
    }
}

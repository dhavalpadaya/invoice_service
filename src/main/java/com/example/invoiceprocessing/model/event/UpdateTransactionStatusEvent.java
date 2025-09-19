package com.example.invoiceprocessing.model.event;

import com.example.invoiceprocessing.enums.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class UpdateTransactionStatusEvent {
    List<String> transactionIds;
    TransactionStatus status;
}

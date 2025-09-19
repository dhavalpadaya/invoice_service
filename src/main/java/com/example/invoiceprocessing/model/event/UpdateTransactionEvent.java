package com.example.invoiceprocessing.model.event;

import com.example.invoiceprocessing.model.db.Transaction;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class UpdateTransactionEvent {
    List<Transaction> transactionList;
}

package com.example.invoiceprocessing.dto;

import com.example.invoiceprocessing.model.db.Transaction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDetails {
    private List<TransactionDTO> transactionList;

    private void addTransaction(TransactionDTO transaction){
        this.transactionList.add(transaction);
    }
}

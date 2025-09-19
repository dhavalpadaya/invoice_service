package com.example.invoiceprocessing.mapper;

import com.example.invoiceprocessing.dto.TransactionDTO;
import com.example.invoiceprocessing.model.db.Transaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionDTOMapper {

    public TransactionDTO toDTO(Transaction transaction){
        return new TransactionDTO(transaction.getTransactionId(),
            transaction.getCustomerId(),
            transaction.getProductId(),
            transaction.getQuantity(),
            transaction.getUnitPrice(),
            transaction.getTaxRate(),
            transaction.getTaxAmount(),
            transaction.getTotal(),
            transaction.getCurrency().toString(),
            transaction.getStatus().toString());
    }
}

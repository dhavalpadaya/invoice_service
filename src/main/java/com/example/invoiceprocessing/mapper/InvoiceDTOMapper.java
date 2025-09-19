package com.example.invoiceprocessing.mapper;

import com.example.invoiceprocessing.dto.InvoiceDTO;
import com.example.invoiceprocessing.dto.InvoiceDetails;
import com.example.invoiceprocessing.dto.InvoiceHeader;
import com.example.invoiceprocessing.dto.TransactionDTO;
import com.example.invoiceprocessing.model.db.Invoice;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InvoiceDTOMapper {

    TransactionDTOMapper transactionDTOMapper;

    public InvoiceDTOMapper(TransactionDTOMapper transactionDTOMapper){
        this.transactionDTOMapper = transactionDTOMapper;
    }

    public InvoiceDTO toDTO(Invoice invoice){
        InvoiceHeader invoiceHeader = new InvoiceHeader(
                invoice.getInvoiceId(),
                invoice.getCustomerId(),
                invoice.getInvoiceDate(),
                invoice.getCurrency(),
                invoice.getTotalAmount(),
                invoice.getTotalTax(),
                invoice.getTotalItems(),
                invoice.getStatus()
        );

        List<TransactionDTO> transactionDTOList = invoice.getTransactionList()
                .stream().map(transaction -> transactionDTOMapper.toDTO(transaction))
                .toList();

        InvoiceDetails invoiceDetails = new InvoiceDetails(transactionDTOList);

        return new InvoiceDTO(invoiceHeader, invoiceDetails);
    }
}

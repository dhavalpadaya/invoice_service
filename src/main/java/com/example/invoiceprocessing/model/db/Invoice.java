package com.example.invoiceprocessing.model.db;

import com.example.invoiceprocessing.enums.Currency;
import com.example.invoiceprocessing.enums.InvoiceStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "invoice")
public class Invoice {
    @Id
    private String invoiceId;
    private String customerId;
    private Date invoiceDate;
    @Enumerated(EnumType.STRING)
    private Currency currency;
    private double totalAmount;
    private double totalTax;
    private int totalItems;
    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;
    @ManyToMany
    @JoinTable(
            name = "invoice_transaction",
            joinColumns = @JoinColumn(name = "invoiceId"),
            inverseJoinColumns = @JoinColumn(name = "transactionId")
    )
    private List<Transaction> transactionList = new ArrayList<>();
}

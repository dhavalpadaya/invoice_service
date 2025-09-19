package com.example.invoiceprocessing.model.db;

import com.example.invoiceprocessing.enums.Currency;
import com.example.invoiceprocessing.enums.TransactionStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "transaction")
@AllArgsConstructor
@Data
@NoArgsConstructor
public class Transaction {
    @Id
    private String transactionId;
    private String customerId;
    private String productId;
    private int quantity;
    private double unitPrice;
    @ColumnDefault("0")
    private double taxRate;
    @ColumnDefault("0")
    private double taxAmount;
    @ColumnDefault("0")
    private double total;
    @Enumerated(EnumType.STRING)
    private Currency currency;
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private TransactionStatus status;
}

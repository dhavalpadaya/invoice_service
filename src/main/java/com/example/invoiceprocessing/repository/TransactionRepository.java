package com.example.invoiceprocessing.repository;

import com.example.invoiceprocessing.enums.TransactionStatus;
import com.example.invoiceprocessing.model.db.Transaction;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {

    List<Transaction> findByCustomerIdAndStatusIn(String customerId, List<TransactionStatus> statuses, Pageable pageable);

    @Transactional
    @Modifying
    @Query("UPDATE Transaction t SET t.status = :status WHERE t.transactionId IN :transactionIds")
    int updateStatusInBatch(@Param("transactionIds") List<String> transactionIds,
                            @Param("status") TransactionStatus status);

}
package com.example.invoiceprocessing.service;

import com.example.invoiceprocessing.enums.ErrorCode;
import com.example.invoiceprocessing.enums.TransactionStatus;
import com.example.invoiceprocessing.exceptions.InvoiceGenerationException;
import com.example.invoiceprocessing.model.db.Transaction;
import com.example.invoiceprocessing.repository.TransactionRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TransactionService {

    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);

    private final TransactionRepository transactionRepository;
    private final List<TransactionStatus> pendingTransactionStatus;
    private final MeterRegistry meterRegistry;

    public TransactionService(TransactionRepository transactionRepository, MeterRegistry meterRegistry) {
        this.transactionRepository = transactionRepository;
        this.pendingTransactionStatus = List.of(
                TransactionStatus.PENDING,
                TransactionStatus.FAILED,
                TransactionStatus.ENRICHED
        );
        this.meterRegistry = meterRegistry;
        logger.debug("Initialized TransactionService with pending statuses: {}", pendingTransactionStatus);
    }

    @Transactional(readOnly = true)
    public List<Transaction> fetchTransactions(String customerId, int maxTransactions) {
        logger.info("Fetching transactions for customerId: {}", customerId);

        Timer.Sample sample = Timer.start(meterRegistry);

        List<Transaction> transactions;

        try {
            Pageable limit = PageRequest.of(0, maxTransactions);
            transactions = transactionRepository.findByCustomerIdAndStatusIn(customerId, pendingTransactionStatus, limit);

            meterRegistry.counter("transaction.fetch.count.success").increment();
            sample.stop(meterRegistry.timer("transaction.fetch.time"));

            logger.info("Fetched {} transactions for customerId: {}", transactions.size(), customerId);
        } catch (Exception e) {
            meterRegistry.counter("transaction.fetch.count.failure").increment();
            sample.stop(meterRegistry.timer("transaction.fetch.time"));
            logger.error("Error fetching transactions for customerId: {}", customerId, e);
            throw new InvoiceGenerationException(ErrorCode.DB_READ_ERROR,
                    "Error occurred while fetching transactions for " + customerId);
        }

        if (transactions.isEmpty()) {
            logger.warn("No transactions found for customerId: {}", customerId);
            throw new InvoiceGenerationException(ErrorCode.TRANSACTIONS_NOT_FOUND,
                    "No Transactions found for given customerId " + customerId);
        }

        logger.debug("Returning {} transactions for customerId: {}", transactions.size(), customerId);
        return transactions;
    }

    @Transactional
    public void updateAllTransactions(List<Transaction> transactions) {
        logger.info("Updating {} transactions in batch", transactions.size());

        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            transactionRepository.saveAll(transactions);
            meterRegistry.counter("transaction.update.count.success").increment();
            sample.stop(meterRegistry.timer("transaction.update.time"));

            logger.info("Successfully updated transactions in batch");

        } catch (Exception e) {
            meterRegistry.counter("transaction.update.count.failure").increment();
            sample.stop(meterRegistry.timer("transaction.update.time"));
            logger.error("Failed to update transactions", e);
            throw new InvoiceGenerationException(ErrorCode.DB_UPDATE_ERROR,
                    "Error occurred while updating transactions.");
        }
    }

    @Transactional
    public void updateTransactionStatus(List<String> transactionIds, TransactionStatus status) {
        logger.info("Updating status to {} for {} transactions", status, transactionIds.size());

        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            transactionRepository.updateStatusInBatch(transactionIds, status);
            meterRegistry.counter("transaction.updateStatus.count.success").increment();
            sample.stop(meterRegistry.timer("transaction.updateStatus.time"));

            logger.info("Successfully updated status to {} for {} transactions", status, transactionIds.size());

        } catch (Exception e) {
            meterRegistry.counter("transaction.updateStatus.count.failure").increment();
            sample.stop(meterRegistry.timer("transaction.updateStatus.time"));
            logger.error("Failed to update status for transactions", e);
            throw new InvoiceGenerationException(ErrorCode.DB_UPDATE_ERROR,
                    "Error occurred while updating transactions.");
        }
    }
}
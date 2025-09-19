package com.example.invoiceprocessing.service;

import com.example.invoiceprocessing.enums.Currency;
import com.example.invoiceprocessing.enums.ErrorCode;
import com.example.invoiceprocessing.enums.InvoiceStatus;
import com.example.invoiceprocessing.enums.TransactionStatus;
import com.example.invoiceprocessing.exceptions.ExternalAPIException;
import com.example.invoiceprocessing.exceptions.InvoiceGenerationException;
import com.example.invoiceprocessing.model.db.Invoice;
import com.example.invoiceprocessing.model.db.Transaction;
import com.example.invoiceprocessing.repository.InvoiceRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class InvoiceService {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceService.class);

    private final InvoiceRepository invoiceRepository;
    private final RedisService redisService;
    private final TransactionService transactionService;
    private final EnrichmentService enrichmentService;
    private final MeterRegistry meterRegistry;

    public InvoiceService(InvoiceRepository invoiceRepository,
                          EnrichmentService enrichmentService,
                          RedisService redisService,
                          TransactionService transactionService,
                          MeterRegistry meterRegistry) {
        this.invoiceRepository = invoiceRepository;
        this.redisService = redisService;
        this.transactionService = transactionService;
        this.enrichmentService = enrichmentService;
        this.meterRegistry = meterRegistry;
    }

    public Invoice processInvoice(String customerId, int maxTransactions) {
        logger.info("Starting invoice generation for customerId: {}", customerId);

        Timer.Sample sample = Timer.start(meterRegistry);
        meterRegistry.counter("invoice.generation.request.count").increment();

        String invoiceId = redisService.generateInvoiceId();
        logger.debug("Generated invoiceId: {}", invoiceId);

        if (!redisService.acquireLock(customerId, invoiceId)) {
            logger.warn("Invoice generation already in progress for customerId: {}", customerId);
            throw new InvoiceGenerationException(ErrorCode.INVOICE_GENERATION_ALREADY_IN_PROGRESS,
                    "Invoice generation already in progress for customerId: " + customerId);
        }

        List<String> transactionIds = new ArrayList<>();
        Invoice invoice;
        try {
            List<Transaction> transactions = transactionService.fetchTransactions(customerId, maxTransactions);
            logger.info("Fetched {} transactions for customerId: {}", transactions.size(), customerId);

            transactionIds = transactions.stream()
                    .map(Transaction::getTransactionId)
                    .toList();
            logger.debug("Collected {} transaction IDs for customerId: {}", transactionIds.size(), customerId);

            logger.debug("Starting enrichment for customerId: {}", customerId);
            List<Transaction> enrichedTransactions = enrichmentService.enrichTransactions(transactions);

            invoice = generateInvoice(invoiceId, customerId, enrichedTransactions);
            logger.info("Invoice generated successfully for customerId: {}", customerId);

            transactionService.updateAllTransactions(enrichedTransactions);
            logger.info("Updated transaction status to INVOICED for customerId: {}", customerId);

            storeInvoice(invoice);

            meterRegistry.counter("invoice.generation.success.count").increment();
            sample.stop(meterRegistry.timer("invoice.generation.duration"));
        } catch (ExternalAPIException | InvoiceGenerationException ex) {
            meterRegistry.counter("invoice.generation.failure.count").increment();
            sample.stop(meterRegistry.timer("invoice.generation.duration"));

            logger.error("Invoice generation failed due to known exception for customerId: {}", customerId, ex);
            if(!transactionIds.isEmpty()) transactionService.updateTransactionStatus(transactionIds, TransactionStatus.FAILED);
            throw ex;
        } catch (Exception ex) {
            meterRegistry.counter("invoice.generation.failure.count").increment();
            sample.stop(meterRegistry.timer("invoice.generation.duration"));

            logger.error("Unexpected error during invoice generation for customerId: {}", customerId, ex);
            if(!transactionIds.isEmpty()) transactionService.updateTransactionStatus(transactionIds, TransactionStatus.FAILED);
            throw ex;
        } finally {
            logger.debug("Releasing Redis lock for customerId: {}", customerId);
            redisService.releaseLock(customerId);
        }

        return invoice;
    }

    @Transactional
    @Async
    private void storeInvoice(Invoice invoice) {
        logger.debug("Storing invoice with ID: {} for customerId: {}", invoice.getInvoiceId(), invoice.getCustomerId());

        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            invoiceRepository.save(invoice);
            meterRegistry.counter("invoice.store.success.count").increment();
            logger.info("Invoice persisted for customerId: {}", invoice.getCustomerId());
        } catch (Exception e) {
            meterRegistry.counter("invoice.store.failure.count").increment();
            logger.error("Failed to persist invoice for customerId: {}", invoice.getCustomerId(), e);
        } finally {
            sample.stop(meterRegistry.timer("invoice.store.duration"));
        }
    }

    private Invoice generateInvoice(String invoiceId, String customerId, List<Transaction> transactionList) {
        logger.debug("Generating invoice object for customerId: {}, invoiceId: {}", customerId, invoiceId);

        Currency currency = transactionList.get(0).getCurrency();

        double totalAmount = 0;
        double totalTax = 0;
        int totalItems = 0;

        for (Transaction transaction : transactionList) {
            totalAmount += transaction.getTotal();
            totalTax += transaction.getTaxAmount();
            totalItems += transaction.getQuantity();

            if (currency != transaction.getCurrency()) {
                logger.error("Currency mismatch in transaction {} for customerId: {}", transaction.getTransactionId(), customerId);
                throw new InvoiceGenerationException(ErrorCode.INVOICE_GENERATION_FAILED,
                        "Currency is not same in all transactions");
            }

            transaction.setStatus(TransactionStatus.INVOICED);
        }

        Invoice invoice = new Invoice();
        invoice.setInvoiceId(invoiceId);
        invoice.setCustomerId(customerId);
        invoice.setInvoiceDate(new Date());
        invoice.setTotalAmount(Math.round(totalAmount * 100.0) / 100.0);
        invoice.setTotalTax(Math.round(totalTax * 100.0) / 100.0);
        invoice.setTotalItems(totalItems);
        invoice.setCurrency(currency);
        invoice.setStatus(InvoiceStatus.SUCCESS);
        invoice.setTransactionList(transactionList);

        logger.debug("Invoice object created for customerId: {}, totalAmount: {}, totalTax: {}, totalItems: {}",
                customerId, invoice.getTotalAmount(), invoice.getTotalTax(), invoice.getTotalItems());

        return invoice;
    }
}
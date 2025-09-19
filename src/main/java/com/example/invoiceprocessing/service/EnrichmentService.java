package com.example.invoiceprocessing.service;

import com.example.invoiceprocessing.client.PricingClient;
import com.example.invoiceprocessing.client.TaxClient;
import com.example.invoiceprocessing.enums.ErrorCode;
import com.example.invoiceprocessing.enums.TransactionStatus;
import com.example.invoiceprocessing.exceptions.ExternalAPIException;
import com.example.invoiceprocessing.exceptions.InvoiceGenerationException;
import com.example.invoiceprocessing.model.api.PricingRequest;
import com.example.invoiceprocessing.model.api.PricingResponse;
import com.example.invoiceprocessing.model.api.TaxRequest;
import com.example.invoiceprocessing.model.api.TaxResponse;
import com.example.invoiceprocessing.model.db.Transaction;
import io.github.resilience4j.retry.annotation.Retry;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

@Service
public class EnrichmentService {
    private static final Logger logger = LoggerFactory.getLogger(EnrichmentService.class);

    private final PricingClient pricingClient;
    private final TaxClient taxClient;
    private final Executor enrichmentExecutor;
    private final MeterRegistry meterRegistry;

    public EnrichmentService(PricingClient pricingClient,
                             TaxClient taxClient,
                             @Qualifier("enrichmentExecutor") Executor enrichmentExecutor,
                             MeterRegistry meterRegistry) {
        this.pricingClient = pricingClient;
        this.taxClient = taxClient;
        this.enrichmentExecutor = enrichmentExecutor;
        this.meterRegistry = meterRegistry;
    }

    public List<Transaction> enrichTransactions(List<Transaction> transactions) {
        Timer.Sample sample = Timer.start(meterRegistry);

        logger.info("Starting enrichment for {} transactions", transactions.size());
        meterRegistry.counter("invoice.enrichment.started.count").increment();

        List<CompletableFuture<Transaction>> enrichedFutures = transactions.stream()
                .map(this::enrichTransactionAsync)
                .toList();

        List<Transaction> enrichedTransactions = CompletableFuture
                .allOf(enrichedFutures.toArray(new CompletableFuture[0]))
                .thenApply(v -> enrichedFutures.stream()
                        .map(future -> {
                            try {
                                return future.join();
                            } catch (CompletionException ex) {
                                logger.error("Error during enrichment for transaction", ex);
                                meterRegistry.counter("invoice.enrichment.failed.count").increment();

                                Throwable cause = ex.getCause();
                                if (cause instanceof ExternalAPIException apiEx) {
                                    logger.warn("External API exception during enrichment: {}", apiEx.getMessage());
                                    throw apiEx;
                                }

                                throw new InvoiceGenerationException(ErrorCode.INVOICE_GENERATION_FAILED,
                                        "Error occurred while generating invoice");
                            }
                        })
                        .toList()
                )
                .join();

        sample.stop(meterRegistry.timer("invoice.enrichment.duration"));

        logger.info("Completed enrichment for customer transactions");
        meterRegistry.counter("invoice.enrichment.success.count").increment();

        return enrichedTransactions;
    }

    private CompletableFuture<Transaction> enrichTransactionAsync(Transaction transaction) {
        meterRegistry.counter("invoice.transaction.enrichment.count").increment();

        return CompletableFuture.supplyAsync(() -> {
            logger.debug("Starting enrichment for transactionId: {}", transaction.getTransactionId());
            try {
                PricingResponse pricingResponse = invokePricingAPI(new PricingRequest(transaction.getProductId()));
                logger.debug("Received pricing response for productId: {}", transaction.getProductId());

                double totalAmount = transaction.getQuantity() * transaction.getUnitPrice();
                TaxResponse taxResponse = invokeTaxAPI(new TaxRequest(transaction.getTransactionId(), totalAmount));
                logger.debug("Received tax response for transactionId: {}", transaction.getTransactionId());

                if (pricingResponse == null || taxResponse == null) {
                    logger.error("Null response from pricing or tax API for transactionId: {}", transaction.getTransactionId());
                    throw new RuntimeException("Null response from external API");
                }

                transaction.setTaxRate(taxResponse.getTaxRate());
                transaction.setTaxAmount(Math.round(taxResponse.getTaxAmount() * 100.0) / 100.0);
                double total = totalAmount + taxResponse.getTaxAmount();
                transaction.setTotal(Math.round(total * 100.0) / 100.0);
                transaction.setStatus(TransactionStatus.ENRICHED);

                logger.debug("Enrichment completed for transactionId: {}, total: {}, tax: {}, taxRate: {}",
                        transaction.getTransactionId(), transaction.getTotal(), transaction.getTaxAmount(), transaction.getTaxRate());
            } catch (Exception e) {
                logger.error("Failed enrichment for transactionId: {}", transaction.getTransactionId(), e);
                throw new ExternalAPIException(ErrorCode.EXTERNAL_API_ERROR,
                        "Failed enrichment for " + transaction.getTransactionId());
            }

            return transaction;
        }, enrichmentExecutor);
    }

    @Retry(name = "pricingAPIRetry")
    private PricingResponse invokePricingAPI(PricingRequest pricingRequest) {
        logger.debug("Invoking pricing API for productId: {}", pricingRequest.getProductId());
        long start = System.currentTimeMillis();
        PricingResponse response = pricingClient.getPricing(pricingRequest);
        long end = System.currentTimeMillis();
        logger.debug("Pricing API response received for productId: {}", pricingRequest.getProductId());
        meterRegistry.timer("invoice.pricing.api.duration").record(end - start, TimeUnit.MILLISECONDS);
        return response;
    }

    @Retry(name = "taxAPIRetry")
    private TaxResponse invokeTaxAPI(TaxRequest taxRequest) {
        logger.debug("Invoking tax API for transactionId: {}", taxRequest.getTransactionId());
        long start = System.currentTimeMillis();
        TaxResponse response = taxClient.getTax(taxRequest);
        long end = System.currentTimeMillis();
        logger.debug("Tax API response received for transactionId: {}", taxRequest.getTransactionId());
        meterRegistry.timer("invoice.tax.api.duration").record(end - start, TimeUnit.MILLISECONDS);
        return response;
    }
}
package com.example.invoiceprocessing.controller;

import com.example.invoiceprocessing.dto.ErrorResponse;
import com.example.invoiceprocessing.dto.InvoiceDTO;
import com.example.invoiceprocessing.enums.ErrorCode;
import com.example.invoiceprocessing.enums.InvoiceStatus;
import com.example.invoiceprocessing.mapper.InvoiceDTOMapper;
import com.example.invoiceprocessing.model.db.Invoice;
import com.example.invoiceprocessing.service.InvoiceService;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/invoice")
public class InvoiceController {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceController.class);

    @Value("${invoice.max-transactions}")
    private int maxTransactionsLimit;

    private final InvoiceService invoiceService;
    private final InvoiceDTOMapper invoiceDTOMapper;
    private final MeterRegistry meterRegistry;

    public InvoiceController(InvoiceService invoiceService,
                             InvoiceDTOMapper invoiceDTOMapper,
                             MeterRegistry meterRegistry) {
        this.invoiceService = invoiceService;
        this.invoiceDTOMapper = invoiceDTOMapper;
        this.meterRegistry = meterRegistry;
    }

    @GetMapping("/generate")
    private ResponseEntity<?> generateInvoice(@RequestParam(name = "customerId", required = true) String customerId,
                                              @RequestParam(name = "max", required = false) Integer maxTransactions) {
        meterRegistry.counter("invoice.generate.requests").increment();

        logger.info("Received invoice generation request for customerId: {} with maxTransactions {}", customerId, maxTransactions);

        //set maxTransactions at higher limit if not passed
        if(maxTransactions == null){
            maxTransactions = maxTransactionsLimit;
            logger.info("Setting default value {} to maxTransactions", maxTransactions);
        }



        if (customerId == null || customerId.isBlank()) {
            meterRegistry.counter("invoice.generate.validation.failed").increment();
            logger.warn("Invalid customerId received: {}", customerId);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ErrorResponse.builder()
                            .errorCode(ErrorCode.INVALID_REQUEST)
                            .status(InvoiceStatus.FAILED)
                            .errorMessage("Invalid customerId")
                            .build());
        } else if(maxTransactions > maxTransactionsLimit){
            meterRegistry.counter("invoice.generate.validation.failed").increment();
            logger.warn("maxTransactions value {} is greater than allowed limit {}", maxTransactions, maxTransactionsLimit);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ErrorResponse.builder()
                            .errorCode(ErrorCode.INVALID_REQUEST)
                            .status(InvoiceStatus.FAILED)
                            .errorMessage("maxTransactions value "+maxTransactions+" is greater than allowed limit "+maxTransactionsLimit)
                            .build());
        }

        Timer.Sample sample = Timer.start(meterRegistry);
        Invoice invoice = invoiceService.processInvoice(customerId, maxTransactions);
        InvoiceDTO invoiceDTO = invoiceDTOMapper.toDTO(invoice);

        meterRegistry.counter("invoice.generate.success").increment();
        sample.stop(meterRegistry.timer("invoice.generate.processing.time"));
        logger.info("Invoice generated successfully for customerId: {}", customerId);
        return ResponseEntity.ok(invoiceDTO);
    }
}
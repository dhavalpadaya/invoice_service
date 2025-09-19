package com.example.invoiceprocessing.client;

import com.example.invoiceprocessing.model.api.TaxRequest;
import com.example.invoiceprocessing.model.api.TaxResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class TaxClient {
    List<Double> taxRates;

    public TaxClient(){
        taxRates = new ArrayList<>();

        taxRates.add(0.0);
        taxRates.add(0.05);
        taxRates.add(0.18);
        taxRates.add(0.28);
    }

    public TaxResponse getTax(TaxRequest taxRequest){
        //mocking latency of 20ms to 40ms
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(20, 41));
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        Double randomTaxRate = taxRates.get(ThreadLocalRandom.current().nextInt(taxRates.size()));

        return new TaxResponse(taxRequest.getTransactionId(), randomTaxRate, taxRequest.getTransactionAmount() * randomTaxRate);
    }
}

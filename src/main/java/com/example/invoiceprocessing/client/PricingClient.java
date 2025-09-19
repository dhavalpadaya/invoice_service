package com.example.invoiceprocessing.client;

import com.example.invoiceprocessing.model.api.PricingRequest;
import com.example.invoiceprocessing.model.api.PricingResponse;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class PricingClient {

    Map<String, PricingResponse> pricingMap;

    public PricingClient(){
         pricingMap = new HashMap<>();

        pricingMap.put("PROD1001", new PricingResponse("PROD1001", 120.0, false));
        pricingMap.put("PROD1002", new PricingResponse("PROD1002", 95.0, true));
        pricingMap.put("PROD1003", new PricingResponse("PROD1003", 80.0, true));
        pricingMap.put("PROD1004", new PricingResponse("PROD1004", 150.0, false));
        pricingMap.put("PROD1005", new PricingResponse("PROD1005", 110.0, true));
        pricingMap.put("PROD1006", new PricingResponse("PROD1006", 99.0, false));
        pricingMap.put("PROD1007", new PricingResponse("PROD1007", 75.0, true));
        pricingMap.put("PROD1008", new PricingResponse("PROD1008", 130.0, false));
        pricingMap.put("PROD1009", new PricingResponse("PROD1009", 105.0, true));
        pricingMap.put("PROD1010", new PricingResponse("PROD1010", 88.0, false));
        pricingMap.put("PROD1011", new PricingResponse("PROD1011", 92.0, true));
        pricingMap.put("PROD1012", new PricingResponse("PROD1012", 115.0, false));
        pricingMap.put("PROD1013", new PricingResponse("PROD1013", 102.0, true));
        pricingMap.put("PROD1014", new PricingResponse("PROD1014", 97.0, false));
        pricingMap.put("PROD1015", new PricingResponse("PROD1015", 85.0, true));
        pricingMap.put("PROD1016", new PricingResponse("PROD1016", 140.0, false));
        pricingMap.put("PROD1017", new PricingResponse("PROD1017", 90.0, true));
        pricingMap.put("PROD1018", new PricingResponse("PROD1018", 100.0, false));
        pricingMap.put("PROD1019", new PricingResponse("PROD1019", 78.0, true));
        pricingMap.put("PROD1020", new PricingResponse("PROD1020", 125.0, false));
    }

    public PricingResponse getPricing(PricingRequest pricingRequest) {
        //mocking latency of 20ms to 40ms
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(20, 41));
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        if(!pricingMap.containsKey(pricingRequest.getProductId())){
            throw new RuntimeException("Product is not available");
        }
        return pricingMap.get(pricingRequest.getProductId());
    }
}

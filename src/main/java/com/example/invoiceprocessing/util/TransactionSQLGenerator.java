package com.example.invoiceprocessing.util;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;
import java.util.Random;

public class TransactionSQLGenerator {
    public static void main(String[] args) throws Exception {
        PrintWriter writer = new PrintWriter(new FileWriter("src/main/resources/data.sql"));
        Random rand = new Random();

        writer.println("INSERT INTO public.transaction (transaction_id, currency, customer_id, product_id, quantity, tax_amount, tax_rate, total, status, unit_price) VALUES");
        int startRange = 1;
        List<String> customerIdList = List.of("CUST1001",
                "CUST1002",
                "CUST1003",
                "CUST1004",
                "CUST1005",
                "CUST1006",
                "CUST1007",
                "CUST1008",
                "CUST1009",
                "CUST1010");
        int numberOfCustomerIds = customerIdList.size();
        for(String customerId : customerIdList){
            for (int i = 1; i <= 10000; i++) {
                String txnId = String.format("TXN%06d", startRange);
                String productId = String.format("PROD10%02d", (Math.abs(i - 101) % 20) + 1);
                int quantity = rand.nextInt(5) + 1;
                int unitPrice = rand.nextInt(901) + 100;

                writer.printf("('%s', 'USD', '%s', '%s', %d, 0, 0, 0, 'PENDING', %d)%s%n",
                        txnId, customerId, productId, quantity, unitPrice, (startRange < (10000 * numberOfCustomerIds) ? "," : ";"));
                startRange++;
            }
        }

        writer.close();
        System.out.println("SQL file generated successfully.");
    }
}
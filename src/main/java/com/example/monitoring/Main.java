package com.example.monitoring;

import com.example.monitoring.config.ChainConfig;
import com.example.monitoring.model.AnalysisResult;
import com.example.monitoring.model.Transaction;
import com.example.monitoring.service.WhaleMonitoringService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.math.BigDecimal;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Simulate a batch of incoming chain transfer records
        List<Transaction> sampleTransactions = List.of(
            // 1. BTC whale transaction (normal transfer), should alert
            new Transaction("BTC", "tx1", "1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa", "1BvBMSEYstWetqTFn5Au4m4GFg7xJaNVN2", new BigDecimal("600.5")),
            // 2. ETH whale inflow, should alert
            new Transaction("ETH", "tx2", "0xAb5801a7D398351b8bE11C439e05C5B3259aeC9B", ChainConfig.MY_MONITORED_ADDRESSES.get("ETH"), new BigDecimal("1500.0")),
            // 3. ETH whale transaction (normal transfer), should NOT alert
            new Transaction("ETH", "tx3", "0xAb5801a7D398351b8bE11C439e05C5B3259aeC9B", "0x1Db3439a222C519ab44bb1144fC28167b4Fa6EE6", new BigDecimal("2000.0")),
            // 4. SOL whale outflow, should alert
            new Transaction("SOL", "tx4", ChainConfig.MY_MONITORED_ADDRESSES.get("SOL"), "GdnSy2q2BGt2y2s4g2o2g2s4g2o2g2s4g2o2g2s4g2o2", new BigDecimal("8000.0")),
            // 5. SOL whale inflow, should NOT alert
            new Transaction("SOL", "tx5", "GdnSy2q2BGt2y2s4g2o2g2s4g2o2g2s4g2o2g2s4g2o2", ChainConfig.MY_MONITORED_ADDRESSES.get("SOL"), new BigDecimal("10000.0")),
            // 6. Normal transaction, should NOT alert
            new Transaction("BTC", "tx6", "3J98t1WpEZ73CNmQviecrnyiWrnqRhWNLy", "bc1qar0srrr7xfkvy5l643lydnw9re59gtzzwf5mdq", new BigDecimal("10.0")),
            // 7. Invalid address, should alert
            new Transaction("ETH", "tx7", "invalid-eth-address", ChainConfig.MY_MONITORED_ADDRESSES.get("ETH"), new BigDecimal("50.0")),
            // 8. Unsupported chain, should alert
            new Transaction("DOGE", "tx8", "D7ygrb3wgs5s2wL1UPv5t5yW4xP1Q2g3h4", "DAi2x3y4z5s6t7u8v9w0x1y2z3a4b5c6d7e8", new BigDecimal("1000000"))
        );

        // Initialize the service
        WhaleMonitoringService monitoringService = new WhaleMonitoringService();

        // Process the batch of transactions
        List<AnalysisResult> analysisResults = monitoringService.processBatch(sampleTransactions);

        // Print the results as a formatted JSON
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        System.out.println(gson.toJson(analysisResults));
    }
}

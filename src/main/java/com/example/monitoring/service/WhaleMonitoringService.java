package com.example.monitoring.service;

import com.example.monitoring.model.AnalysisResult;
import com.example.monitoring.model.Transaction;
import com.example.monitoring.processor.BtcProcessor;
import com.example.monitoring.processor.AbstractChainProcessor;
import com.example.monitoring.processor.EthProcessor;
import com.example.monitoring.processor.SolProcessor;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class WhaleMonitoringService {

    private final Map<String, AbstractChainProcessor> processors;

    public WhaleMonitoringService() {
        this.processors = Map.of(
            "BTC", new BtcProcessor(),
            "ETH", new EthProcessor(),
            "SOL", new SolProcessor()
        );
    }

    public Optional<AbstractChainProcessor> getProcessor(String chainName) {
        return Optional.ofNullable(processors.get(chainName));
    }

    public List<AnalysisResult> processBatch(List<Transaction> transactions) {
        return transactions.stream()
            .map(tx -> {
                Optional<AbstractChainProcessor> processorOpt = getProcessor(tx.chain());
                if (processorOpt.isPresent()) {
                    return processorOpt.get().processTransaction(tx);
                } else {
                    return AnalysisResult.error(tx, "Unsupported chain", "No processor available for chain: " + tx.chain());
                }
            })
            .collect(Collectors.toList());
    }
}

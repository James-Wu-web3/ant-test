package com.example.monitoring.processor;

import com.example.monitoring.config.ChainConfig;
import com.example.monitoring.model.AnalysisResult;
import com.example.monitoring.model.Transaction;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class AbstractChainProcessor {

    protected final String chainName;
    protected final BigDecimal whaleThreshold;
    protected final String myAddress;

    public AbstractChainProcessor(String chainName) {
        this.chainName = chainName;
        this.whaleThreshold = ChainConfig.WHALE_THRESHOLDS.get(chainName);
        this.myAddress = ChainConfig.MY_MONITORED_ADDRESSES.get(chainName);
        if (whaleThreshold == null || myAddress == null) {
            throw new IllegalArgumentException("Unsupported or unconfigured chain: " + chainName);
        }
    }

    public abstract boolean isAddressValid(String address);

    public boolean isWhaleTransaction(Transaction tx) {
        return tx.amount().compareTo(whaleThreshold) >= 0;
    }

    public String getDirection(Transaction tx) {
        boolean isFromMyAddress = Objects.equals(tx.fromAddress(), myAddress);
        boolean isToMyAddress = Objects.equals(tx.toAddress(), myAddress);

        if (isToMyAddress && !isFromMyAddress) {
            return "Inflow";
        }
        if (isFromMyAddress && !isToMyAddress) {
            return "Outflow";
        }
        if (isFromMyAddress) { // and isToMyAddress
            return "Internal Transfer";
        }
        return "Normal Transfer";
    }

    public abstract AlertResult checkRiskAndAlert(Transaction tx, boolean isWhale, String direction);

    public AnalysisResult processTransaction(Transaction tx) {
        if (!isAddressValid(tx.fromAddress()) || !isAddressValid(tx.toAddress())) {
            return AnalysisResult.error(tx, "Invalid address format", "Invalid address detected on " + chainName + " chain.");
        }

        boolean isWhale = isWhaleTransaction(tx);
        String direction = getDirection(tx);
        AlertResult alertResult = checkRiskAndAlert(tx, isWhale, direction);

        return new AnalysisResult(tx, isWhale, direction, alertResult.isAlert(), alertResult.reason());
    }

    public record AlertResult(boolean isAlert, String reason) {}
}

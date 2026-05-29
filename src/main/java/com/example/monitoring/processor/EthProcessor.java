package com.example.monitoring.processor;

import com.example.monitoring.model.Transaction;

import java.util.regex.Pattern;

public class EthProcessor extends AbstractChainProcessor {

    private static final Pattern ETH_ADDRESS_PATTERN = Pattern.compile("0x[a-fA-F0-9]{40}");

    public EthProcessor() {
        super("ETH");
    }

    @Override
    public boolean isAddressValid(String address) {
        return ETH_ADDRESS_PATTERN.matcher(address).matches();
    }

    @Override
    public AlertResult checkRiskAndAlert(Transaction tx, boolean isWhale, String direction) {
        // ETH risk rule: only alert on whale transactions related to our monitored address (inflow or outflow)
        if (isWhale && (direction.equals("Inflow") || direction.equals("Outflow"))) {
            return new AlertResult(true, "ETH whale " + direction.toLowerCase() + " detected (" + tx.amount() + " ETH).");
        }
        if (isWhale) {
            return new AlertResult(false, "Whale transaction between third parties, no alert.");
        }
        return new AlertResult(false, "Not a whale transaction.");
    }
}

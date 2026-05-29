package com.example.monitoring.processor;

import com.example.monitoring.model.Transaction;

public class SolProcessor extends AbstractChainProcessor {

    public SolProcessor() {
        super("SOL");
    }

    @Override
    public boolean isAddressValid(String address) {
        // Simplified check: Solana addresses are Base58 encoded and typically between 32 and 44 characters.
        // A real implementation would use a Solana library for accurate validation.
        return address.matches("[1-9A-HJ-NP-Za-km-z]+") && address.length() >= 32 && address.length() <= 44;
    }

    @Override
    public AlertResult checkRiskAndAlert(Transaction tx, boolean isWhale, String direction) {
        // SOL risk rule: only alert on whale outflows, as this could mean assets are being moved away.
        if (isWhale && direction.equals("Outflow")) {
            return new AlertResult(true, "High-risk SOL whale outflow detected (" + tx.amount() + " SOL).");
        }
        if (isWhale) {
            return new AlertResult(false, "Whale " + direction.toLowerCase() + " is not an outflow, no alert.");
        }
        return new AlertResult(false, "Not a whale transaction.");
    }
}

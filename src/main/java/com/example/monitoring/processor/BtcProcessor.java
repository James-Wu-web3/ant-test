package com.example.monitoring.processor;

import com.example.monitoring.model.Transaction;

public class BtcProcessor extends AbstractChainProcessor {

    public BtcProcessor() {
        super("BTC");
    }

    @Override
    public boolean isAddressValid(String address) {
        // Simplified check for P2PKH, P2SH, or Bech32 addresses
        return address.startsWith("1") || address.startsWith("3") || address.startsWith("bc1");
    }

    @Override
    public AlertResult checkRiskAndAlert(Transaction tx, boolean isWhale, String direction) {
        // BTC risk rule: any whale transaction (regardless of direction) triggers an alert
        if (isWhale) {
            return new AlertResult(true, "BTC whale transaction detected (" + tx.amount() + " BTC).");
        }
        return new AlertResult(false, "Not a whale transaction.");
    }
}

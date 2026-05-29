package com.example.monitoring.model;

import java.math.BigDecimal;

public record Transaction(
    String chain,
    String txHash,
    String fromAddress,
    String toAddress,
    BigDecimal amount
) {}

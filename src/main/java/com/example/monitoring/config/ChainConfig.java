package com.example.monitoring.config;

import java.math.BigDecimal;
import java.util.Map;

public class ChainConfig {

    public static final Map<String, BigDecimal> WHALE_THRESHOLDS = Map.of(
        "BTC", new BigDecimal("500.0"),
        "ETH", new BigDecimal("1000.0"),
        "SOL", new BigDecimal("5000.0")
    );

    public static final Map<String, String> MY_MONITORED_ADDRESSES = Map.of(
        "BTC", "bc1qxy2kgdygjrsqtzq2n0yrf2493p83kkfjhx0wlh",
        "ETH", "0xDe0B295669a9FD93d5F28D9Ec85E40f4cb697BAe",
        "SOL", "So11111111111111111111111111111111111111112"
    );
}

package com.example.monitoring.model;

public record AnalysisResult(
    Transaction transaction,
    boolean isWhale,
    String direction,
    boolean alertTriggered,
    String reason,
    String error
) {
    // Custom constructor for successful analysis
    public AnalysisResult(Transaction transaction, boolean isWhale, String direction, boolean alertTriggered, String reason) {
        this(transaction, isWhale, direction, alertTriggered, reason, null);
    }

    // Custom constructor for error cases
    public static AnalysisResult error(Transaction transaction, String error, String reason) {
        return new AnalysisResult(transaction, false, null, true, reason, error);
    }
}

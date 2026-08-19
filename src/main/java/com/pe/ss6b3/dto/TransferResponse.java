package com.pe.ss6b3.dto;

public record TransferResponse(
        String transactionId,
        TransactionStatus status,
        String message
) {
    public enum TransactionStatus {
        SUCCESS,
        FAILED
    }
}

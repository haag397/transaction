package org.example.transaction.domain.event;

import lombok.Value;

@Value
public class BatchDepositTransferFailedEvent {
    String transactionId;
    String errorMessage;
}

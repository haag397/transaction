package org.example.transaction.domain.event;

import org.example.transaction.domain.model.TransactionResponseStatus;
import lombok.Value;

@Value
public class TransactionStateUpdatedEvent {
    String transactionId;
    TransactionResponseStatus transactionResponseStatus;
}

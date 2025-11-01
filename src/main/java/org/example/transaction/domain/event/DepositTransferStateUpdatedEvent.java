package org.example.transaction.domain.event;

import org.example.transaction.domain.model.BatchDepositTransferStatus;
import org.example.transaction.domain.model.TransactionResponseStatus;
import lombok.Value;

@Value
public class DepositTransferStateUpdatedEvent {
    String transactionId;
    TransactionResponseStatus transactionResponseStatus;
}

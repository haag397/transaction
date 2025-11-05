package org.example.transaction.domain.event;

import org.example.transaction.domain.model.TransactionResponseStatus;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BatchDepositTransferedEvent {
    String transactionId;
    String transactionDate;
    String transactionCode;
    Long sourceAmount;
    TransactionResponseStatus transactionResponseStatus;
}

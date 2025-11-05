package org.example.transaction.domain.event;

import org.example.transaction.domain.model.TransactionResponseStatus;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SatnaTransferredEvent {
    String transactionId;
    String transactionDate;
    String transactionCode;
    Long amount;
    String receiverName;
    String receiverLastName;
    String destinationDepNum;
    String sourceDepNum;
    String userReferenceNumber;
    TransactionResponseStatus transactionResponseStatus;
}


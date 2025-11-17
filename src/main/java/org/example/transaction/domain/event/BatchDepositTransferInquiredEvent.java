package org.example.transaction.domain.event;

import org.example.transaction.domain.model.TransactionResponseStatus;
import org.example.transaction.domain.model.TransactionSubType;
import org.example.transaction.domain.model.TransactionType;
import lombok.Value;

@Value
public class BatchDepositTransferInquiredEvent {
    String transactionId;
    String transactionCode;
    String transactionDate;
    TransactionResponseStatus status;
    String refNumber;
}

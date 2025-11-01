package org.example.transaction.domain.event;

import org.example.transaction.domain.model.TransactionResponseStatus;
import lombok.Value;

@Value
public class TransactionInquiredEvent {
    String transactionDate;
    String transactionCode;
//    Integer rsCode;
    TransactionResponseStatus transactionStatus;
}

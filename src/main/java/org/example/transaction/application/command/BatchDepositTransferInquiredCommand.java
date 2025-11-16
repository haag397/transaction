package org.example.transaction.application.command;

import org.example.transaction.domain.model.TransactionResponseStatus;
import lombok.Value;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Value
public class BatchDepositTransferInquiredCommand {

    @TargetAggregateIdentifier
    String transactionId;
    String transactionCode;
    String transactionDate;
    TransactionResponseStatus status;
    String refNumber;
}
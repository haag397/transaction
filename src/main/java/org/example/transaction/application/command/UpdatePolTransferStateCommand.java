package org.example.transaction.application.command;

import org.example.transaction.domain.model.TransactionResponseStatus;
import lombok.Value;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Value
public class UpdatePolTransferStateCommand {
    @TargetAggregateIdentifier
    String transactionId;
    TransactionResponseStatus transactionResponseStatus;
}

package org.example.transaction.domain.aggregate;

import org.example.transaction.application.command.BatchDepositTransferCommand;
import org.example.transaction.application.command.TransactionInquiryCommand;
import org.example.transaction.application.command.UpdateDepositTransferStateCommand;
import org.example.transaction.domain.event.BatchDepositTransferedEvent;
import org.example.transaction.domain.event.DepositTransferStateUpdatedEvent;
import org.example.transaction.domain.event.TransactionInquiredEvent;
import org.example.transaction.domain.model.TransactionResponseStatus;
import org.example.transaction.integration.client.core.dto.CreditorDTO;
import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.List;

@Aggregate
@NoArgsConstructor
public class BatchDepositTransferAggregate {
    
    @AggregateIdentifier
    private String transactionId;
    private String documentItemType;
    private String sourceAccount;
    private String branchCode;
    private Long sourceAmount;
    private String sourceComment;
    private String transferBillNumber;
    private List<CreditorDTO> creditors;
    private TransactionResponseStatus transactionStatus;
    private String transactionCode;
    private String transactionDate;

    @CommandHandler
    public BatchDepositTransferAggregate(BatchDepositTransferCommand command) {
        this.transactionId = command.getTransactionId();
        this.documentItemType = command.getDocumentItemType();
        this.sourceAccount = command.getSourceAccount();
        this.branchCode = command.getBranchCode();
        this.sourceAmount = command.getSourceAmount();
        this.sourceComment = command.getSourceComment();
        this.transferBillNumber = command.getTransferBillNumber();
        this.creditors = command.getCreditors();
        this.transactionStatus = TransactionResponseStatus.REQUESTED;

        // Emit event with core response data
        AggregateLifecycle.apply(BatchDepositTransferedEvent.builder()
                .transactionId(this.transactionId)
                .transactionCode(command.getTransactionCode())
                .transactionDate(command.getTransactionDate())
                .build());
    }

    @EventSourcingHandler
    public void on(BatchDepositTransferedEvent event) {
        this.transactionId = event.getTransactionId();
        this.transactionCode = event.getTransactionCode();
        this.transactionDate = event.getTransactionDate();
        if (event.getTransactionResponseStatus() != null) {
            this.transactionStatus = event.getTransactionResponseStatus();
        }
    }

    @CommandHandler
    public void handle(TransactionInquiryCommand command) {
        // Emit transaction inquiry event
        AggregateLifecycle.apply(new TransactionInquiredEvent(
                this.transactionDate,
                this.transactionCode,
                TransactionResponseStatus.TRANSACTION_INQUIRY
        ));
    }

    @EventSourcingHandler
    public void on(TransactionInquiredEvent event) {
        this.transactionStatus = event.getTransactionStatus();
        this.transactionCode = event.getTransactionCode();
        this.transactionDate = event.getTransactionDate();
    }

    @CommandHandler
    public void handle(UpdateDepositTransferStateCommand command) {
        // Emit state update event
        AggregateLifecycle.apply(new DepositTransferStateUpdatedEvent(
                command.getTransactionId(),
                command.getTransactionResponseStatus()
        ));
    }

    @EventSourcingHandler
    public void on(DepositTransferStateUpdatedEvent event) {
        this.transactionStatus = event.getTransactionResponseStatus();
    }
}

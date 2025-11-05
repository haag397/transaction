package org.example.transaction.integration.event.worker;

import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.example.transaction.application.command.UpdateDepositTransferStateCommand;
import org.example.transaction.domain.model.TransactionResponseStatus;
import lombok.AllArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@AllArgsConstructor
public class UpdateTransferStatusToDBWorker {
    
    private final CommandGateway commandGateway;

    @JobWorker(type = "update_db")
    public Map<String, Object> updateDepositTransferStatus(
            @Variable String transactionId
    ) {
        if (transactionId == null || transactionId.isBlank()) {
            throw new RuntimeException("Transaction ID is required");
        }

        TransactionResponseStatus transactionResponseStatus  = TransactionResponseStatus.UPDATED;

        UpdateDepositTransferStateCommand command = new UpdateDepositTransferStateCommand(
                transactionId,
                transactionResponseStatus
        );
        
        commandGateway.sendAndWait(command);
        
        return Map.of(
                "transactionId", transactionId,
                "transactionResponseStatus", transactionResponseStatus
        );
    }
}

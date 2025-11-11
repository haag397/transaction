package org.example.transaction.integration.event.worker;

import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.example.transaction.domain.event.BatchDepositTransferedEvent;
import org.example.transaction.domain.model.TransactionResponseStatus;
import org.example.transaction.integration.client.core.dto.CoreBatchDepositTransferRequestDTO;
import org.example.transaction.integration.client.core.dto.CoreBatchDepositTransferResponseDTO;
import org.example.transaction.integration.client.core.service.CoreService;
import lombok.AllArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@AllArgsConstructor
public class DepositTransferWorker {

    private final CommandGateway commandGateway;
    private final CoreService coreService;

    @JobWorker(type = "deposit_transfer")
    public Map<String, Object> callDepositTransfer(
            @Variable CoreBatchDepositTransferRequestDTO coreBatchDepositTransferRequestDTO
    ) {
        CoreBatchDepositTransferResponseDTO response = coreService.batchDepositTransfer(coreBatchDepositTransferRequestDTO);
//        commandGateway.sendAndWait(
//                BatchDepositTransferedEvent.builder()
//                        .transactionId(response.getTransactionId())
//                        .transactionDate(response.getTransactionDate())
//                        .transactionCode(response.getTransactionCode())
//                        .transactionResponseStatus(TransactionResponseStatus.CALL_CORE).build()
//        );
        commandGateway.sendAndWait(
                new BatchDepositTransferedEvent(
                        response.getTransactionId(),
                        response.getTransactionDate(),
                        response.getTransactionCode(),
                        TransactionResponseStatus.CALL_CORE
                        )
        );
        return Map.of(
                "transactionId", response.getTransactionId(),
                "transactionDate", response.getTransactionDate(),
                "transactionCode", response.getTransactionCode()
        );
    }
}

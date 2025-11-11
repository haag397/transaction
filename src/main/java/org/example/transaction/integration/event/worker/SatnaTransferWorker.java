package org.example.transaction.integration.event.worker;

import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.example.transaction.application.command.SatnaTransferCommand;
import org.example.transaction.integration.client.core.dto.CoreSatnaTransferRequestDTO;
import org.example.transaction.integration.client.core.dto.CoreSatnaTransferResponseDTO;
import org.example.transaction.integration.client.core.service.CoreService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Component;

import java.util.Map;

import static org.example.transaction.utills.TransactionIdGenerator.generate;

@Component
@AllArgsConstructor
@Slf4j
public class SatnaTransferWorker {

    private final CommandGateway commandGateway;
    private final CoreService coreService;

    @JobWorker(type = "satna_transfer")
    public Map<String, Object> processSatnaTransfer(
            @Variable CoreSatnaTransferRequestDTO satnaTransferRequest) {

        if (satnaTransferRequest == null) {
            throw new RuntimeException("SATNA transfer request is required");
        }

        // Generate transactionId if not provided
        String transactionId = satnaTransferRequest.getTransactionId();
        if (transactionId == null || transactionId.isEmpty()) {
            transactionId = generate();
            satnaTransferRequest.setTransactionId(transactionId);
        }

        log.info("Processing SATNA transfer for transactionId: {}", transactionId);

        // Call core service
        CoreSatnaTransferResponseDTO coreResponse = coreService.satnaTransfer(satnaTransferRequest);

        if (coreResponse == null) {
            log.error("Core service returned null for transactionId: {}", transactionId);
            throw new RuntimeException("Failed to process SATNA transfer - core service returned null");
        }

        if (coreResponse.getTransactionId() == null || coreResponse.getTransactionId().isBlank()) {
            log.error("Response transaction ID is null or blank for transactionId: {}", transactionId);
            throw new RuntimeException("Failed to process SATNA transfer - invalid response");
        }

        // Create and send command to SATNA aggregate (always use our generated aggregate identifier)
        SatnaTransferCommand command = new SatnaTransferCommand(
                transactionId,
                satnaTransferRequest.getAmount(),
                satnaTransferRequest.getDestinationDepNum(),
                satnaTransferRequest.getReceiverName(),
                satnaTransferRequest.getReceiverLastName(),
                satnaTransferRequest.getSourceDepNum(),
                satnaTransferRequest.getDescription(),
                satnaTransferRequest.getDetailType(),
                satnaTransferRequest.getIsAutoVerify(),
                satnaTransferRequest.getTransactionBillNumber(),
                satnaTransferRequest.getSenderReturnDepositNumber(),
                satnaTransferRequest.getSenderCustomerNumber(),
                satnaTransferRequest.getCommissionDepositNumber(),
                satnaTransferRequest.getDestBankCode(),
                satnaTransferRequest.getSenderPostalCode(),
                satnaTransferRequest.getSenderNationalCode(),
                satnaTransferRequest.getSenderShahabCode(),
                satnaTransferRequest.getSenderNameOrCompanyType(),
                satnaTransferRequest.getSenderFamilyNameOrCompanyName(),
                satnaTransferRequest.getIsFromBox(),
                coreResponse.getTransactionCode(),
                coreResponse.getTransactionDate(),
                coreResponse.getUserReferenceNumber()
        );

        commandGateway.sendAndWait(command);

        log.info("SATNA transfer processed successfully for transactionId: {}", coreResponse.getTransactionId());

        return Map.of(
                "transactionId", coreResponse.getTransactionId(),
                "transactionCode", coreResponse.getTransactionCode() != null ? coreResponse.getTransactionCode() : "",
                "transactionDate", coreResponse.getTransactionDate() != null ? coreResponse.getTransactionDate() : "",
                "userReferenceNumber", coreResponse.getUserReferenceNumber() != null ? coreResponse.getUserReferenceNumber() : "",
                "accepted", true
        );
    }
}



package org.example.transaction.application.service;

import org.example.transaction.api.write.dto.BatchDepositTransferRequestDTO;
import org.example.transaction.api.write.dto.BatchDepositTransferResponseDTO;
import org.example.transaction.application.command.BatchDepositTransferCommand;
import org.example.transaction.integration.client.core.dto.CoreBatchDepositTransferRequestDTO;
import org.example.transaction.integration.client.core.dto.CoreBatchDepositTransferResponseDTO;
import org.example.transaction.integration.client.core.service.CoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.example.transaction.utills.TransactionIdGenerator.generate;

@Service
@RequiredArgsConstructor
@Slf4j
public class BatchDepositTransferService {

    private final CommandGateway commandGateway;
    private final CoreService coreService;

    public CompletableFuture<BatchDepositTransferResponseDTO> createBatchDepositTransfer(BatchDepositTransferRequestDTO request) {
        String transactionId = generate();

        CoreBatchDepositTransferRequestDTO coreRequest = CoreBatchDepositTransferRequestDTO.builder()
                .transactionId(transactionId)
                .documentItemType(request.getDocumentItemType())
                .sourceAccount(request.getSourceAccount())
                .sourceAmount(request.getSourceAmount())
                .sourceComment(request.getSourceComment())
                .creditors(request.getCreditors())
                .build();

        CoreBatchDepositTransferResponseDTO coreResponse = coreService.batchDepositTransfer(coreRequest);

        if (coreResponse == null) {
            throw new RuntimeException("Failed to process batch deposit transfer - core service returned null");
        }

        // Prepare extraInformation map from request fields
        Map<String, Object> extraInformation = new HashMap<>();
        if (request.getDocumentItemType() != null) {
            extraInformation.put("documentItemType", request.getDocumentItemType());
        }
        if (request.getBranchCode() != null) {
            extraInformation.put("branchCode", request.getBranchCode());
        }
        if (request.getCreditors() != null) {
            extraInformation.put("creditors", request.getCreditors());
        }
        // Set transaction type (default to "deposit-to-deposit" for batch deposit transfers)
        String transactionType = request.getType() != null && !request.getType().isBlank() 
                ? request.getType() 
                : "deposit-to-deposit";
        extraInformation.put("type", transactionType);

        BatchDepositTransferCommand command = BatchDepositTransferCommand.builder()
                .transactionId(transactionId)
                .source(request.getSourceAccount())
                .amount(request.getSourceAmount())
                .description(request.getSourceComment())
                .extraInformation(extraInformation)
                .transactionCode(coreResponse.getResult().getData().getTransactionId())
                .transactionDate(coreResponse.getResult().getData().getTransactionDate())
                .build();

        commandGateway.sendAndWait(command);

        // Map core response to API response DTO
        BatchDepositTransferResponseDTO response = BatchDepositTransferResponseDTO.builder()
                .transactionId(transactionId)
                .transactionDate(coreResponse.getResult().getData().getTransactionDate())
                .transactionCode(coreResponse.getResult().getData().getTransactionId())
                .build();

        return CompletableFuture.completedFuture(response);
    }
}


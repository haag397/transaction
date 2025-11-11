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
import org.axonframework.modelling.command.AggregateStreamCreationException;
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

        // Extract transaction data - try direct fields first, then nested data structure
        String responseTransactionId = null;
        String responseTransactionDate = null;
        String responseTransactionCode = null;

//        if (coreResponse.getResult() != null) {
//            // Try direct fields first (actual response structure)
//            responseTransactionId = coreResponse.getResult().getTransactionId();
//            responseTransactionCode = coreResponse.getResult().getTransactionCode();
//
//            // Try nested data structure (mock/alternative response structure)
//            if (coreResponse.getResult().getData() != null) {
//                CoreBatchDepositTransferResponseDTO.Data data = coreResponse.getResult().getData();
//                // Use data fields if direct fields are null, or for transactionDate
//                if (responseTransactionId == null) {
//                    responseTransactionId = data.getTransactionId();
//                }
//                if (responseTransactionCode == null) {
//                    responseTransactionCode = data.getTransactionCode();
//                }
//                // transactionDate is only in nested data structure
//                responseTransactionDate = data.getTransactionDate();
//            }
//        }

        // Fallback to meta transactionId if still null
        if (responseTransactionId == null && coreResponse.getMeta() != null) {
            responseTransactionId = coreResponse.getMeta().getTransactionId();
        }

        // Use response transactionId if available, otherwise use generated one
        String finalTransactionId = responseTransactionId != null && !responseTransactionId.isBlank() 
                ? responseTransactionId 
                : transactionId;

        Map<String, Object> extraInformation = new HashMap<>();
        if (request.getDocumentItemType() != null) extraInformation.put("documentItemType", request.getDocumentItemType());
        if (request.getBranchCode() != null) extraInformation.put("branchCode", request.getBranchCode());
        if (request.getCreditors() != null) extraInformation.put("creditors", request.getCreditors());

        // Map request into the new command model
        BatchDepositTransferCommand command = new BatchDepositTransferCommand(
                transactionId,                    // transactionId (use from core response if available)
                request.getSourceAccount(),            // source
                null,                                  // sourceTitle (not provided)
                null,                                  // destination (batch - not a single destination)
                null,                                  // destinationTitle
                request.getSourceAmount(),             // amount
                request.getSourceComment(),            // description
                null,                                  // sourceDescription
                null,                                  // extraDescription
                extraInformation,                      // extraInformation
                null,                                  // reason
                responseTransactionCode,               // transactionCode (from core response)
                responseTransactionDate                // transactionDate (from core response)
        );

        commandGateway.sendAndWait(command);

        // Map core response to API response DTO
        BatchDepositTransferResponseDTO response = BatchDepositTransferResponseDTO.builder()
                .transactionId(transactionId)
                .transactionDate(responseTransactionDate)
                .transactionCode(responseTransactionCode)
                .build();

        return CompletableFuture.completedFuture(response);
    }
}


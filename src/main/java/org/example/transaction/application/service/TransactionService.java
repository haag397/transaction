package org.example.transaction.application.service;

import org.example.transaction.api.write.dto.BatchDepositTransferRequestDTO;
import org.example.transaction.application.command.BatchDepositTransferCommand;
import org.example.transaction.domain.model.TransactionSubType;
import org.example.transaction.domain.model.TransactionType;
import org.example.transaction.integration.client.core.dto.CoreDepositAccountHoldersResponseDTO;
import org.example.transaction.integration.client.core.service.CoreService;
import org.example.transaction.query.model.Transaction;
import org.example.transaction.query.repository.TransactionRepository;
import org.example.transaction.utills.TransactionIdGenerator;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final CommandGateway commandGateway;
    private final TransactionRepository repository;
    private final CoreService coreService;


    public String startBatchTransfer(BatchDepositTransferRequestDTO request) {

        String transactionId = TransactionIdGenerator.generate();

        var sourceHolder = coreService.depositAccountHolders(request.getSource());
        String sourceName = extractFullName(sourceHolder);

        var destHolder = coreService.depositAccountHolders(request.getDestination());
        String destName = extractFullName(destHolder);

        commandGateway.send(
                BatchDepositTransferCommand.builder()
                        .transactionId(transactionId)
                        .id(UUID.randomUUID())
                        .source(request.getSource())
                        .sourceTitle(sourceName)
                        .destination(request.getDestination())
                        .destinationTitle(destName)
                        .amount(request.getAmount())
                        .description(request.getDescription())
                        .sourceDescription(request.getSourceDescription())
                        .extraDescription(request.getDescription())
                        .reason(request.getReason())
                        .extraInformation(Map.of(
                                "transferBillNumber", request.getTransferBillNumber()
                        ))
                        .type(TransactionType.ACCOUNT_TRANSFER)
                        .subType(TransactionSubType.charge)
                        .build()
        );

        return transactionId;
    }
    private String extractFullName(CoreDepositAccountHoldersResponseDTO res) {
        var owner = res.getResult().getData().getDepositOwnerInfos().get(0);
        return owner.getFirstName() + " " + owner.getLastName();
    }

    public Transaction getTransaction(String transactionId) {
        return repository.findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
    }
}

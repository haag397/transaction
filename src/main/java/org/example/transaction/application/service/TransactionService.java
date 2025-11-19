package org.example.transaction.application.service;

import org.example.common.dto.QuerySubscriptionDTO;
import org.example.common.orchestration.QueryCommandFlowGateway;
import org.example.transaction.api.write.dto.BatchDepositTransferRequestDTO;
import org.example.transaction.api.write.dto.BatchDepositTransferResponseDTO;
import org.example.transaction.application.command.BatchDepositTransferCommand;
import org.example.transaction.domain.model.TransactionSubType;
import org.example.transaction.domain.model.TransactionType;
import org.example.transaction.integration.client.core.dto.CoreBatchDepositTransferResponseDTO;
import org.example.transaction.integration.client.core.dto.CoreDepositAccountHoldersResponseDTO;
import org.example.transaction.integration.client.core.service.CoreService;
import org.example.transaction.query.model.Transaction;
import org.example.transaction.query.repository.TransactionRepository;
import org.example.transaction.utills.TransactionIdGenerator;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final CommandGateway commandGateway;
    private final TransactionRepository repository;
    private final CoreService coreService;
    private final QueryCommandFlowGateway queryCommandFlowGateway;

//    public CompletableFuture<CoreBatchDepositTransferResponseDTO> startBatchTransfer(
    public CompletableFuture<BatchDepositTransferResponseDTO> startBatchTransfer(

            BatchDepositTransferRequestDTO request) {
        String transactionId = TransactionIdGenerator.generate();
        UUID id = UUID.randomUUID();

        var sourceHolder = coreService.depositAccountHolders(request.getSource());
        String sourceName = extractFullName(sourceHolder);

        var destHolder = coreService.depositAccountHolders(request.getDestination());
        String destName = extractFullName(destHolder);

        BatchDepositTransferCommand command = BatchDepositTransferCommand.builder()
                        .transactionId(transactionId)
                        .id(id)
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
                                "description", request.getDescription()
                        ))
                        .type(TransactionType.ACCOUNT_TRANSFER)
                        .subType(TransactionSubType.charge)
                        .build();

//        return commandGateway.send(command);
        return queryCommandFlowGateway.sendCommandAndWaitForAll(
                command,
                List.of(
                        new QuerySubscriptionDTO<>(
                                new GetTransactionStatusQuery(transactionId),
                                Transaction.class
                        )
                ),
                results -> mapToResponse((Transaction) results.get(Transaction.class)),
                errors -> mapError(errors),
                Duration.ofSeconds(25)
        );
    }
    private String extractFullName(CoreDepositAccountHoldersResponseDTO res) {
        return res.getResult()
                .getData()
                .getDepositOwnerInfos()
                .stream()
                .map(o -> o.getFirstName() + " " + o.getLastName())
                .collect(Collectors.joining(", "));
    }

    public Transaction getTransaction(String transactionId) {
        return repository.findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
    }
    private BatchDepositTransferResponseDTO mapToResponse(Transaction tx) {
        BatchDepositTransferResponseDTO.Data data =
                BatchDepositTransferResponseDTO.Data.builder()
                        .transactionId(tx.getTransactionId())
                        .transactionCode(tx.getTransactionCode())
                        .transactionDate(tx.getTransactionDate() != null ? tx.getTransactionDate().toString() : null)
                        .transactionStatus(tx.getStatus().name())
                        .transactionRefNumber(tx.getRefNumber())
                        .build();

        BatchDepositTransferResponseDTO.Status innerStatus =
                BatchDepositTransferResponseDTO.Status.builder()
                        .code("200")
                        .message("OK")
                        .description(null)
                        .build();

        BatchDepositTransferResponseDTO.Result result =
                BatchDepositTransferResponseDTO.Result.builder()
                        .data(data)
                        .status(innerStatus)
                        .build();

        BatchDepositTransferResponseDTO.Status apiStatus =
                BatchDepositTransferResponseDTO.Status.builder()
                        .code("200")
                        .message("OK")
                        .description(null)
                        .build();

        BatchDepositTransferResponseDTO.Meta meta =
                BatchDepositTransferResponseDTO.Meta.builder()
                        .transactionId(tx.getTransactionId())
                        .build();

        return BatchDepositTransferResponseDTO.builder()
                .result(result)
                .status(apiStatus)
                .meta(meta)
                .build();
    }

    private BatchDepositTransferResponseDTO mapError(Map<Class<?>, Object> errors) {

        BatchDepositTransferResponseDTO.Status status =
                BatchDepositTransferResponseDTO.Status.builder()
                        .code("500")
                        .message("FAILED")
                        .description("Worker returned error or timeout")
                        .build();

        return BatchDepositTransferResponseDTO.builder()
                .status(status)
                .meta(null)
                .result(null)
                .build();
    }
}

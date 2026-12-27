package org.example.transaction.application.service;

import org.example.transaction.api.read.dto.GetTransactionStatusQuery;
import org.example.transaction.api.write.dto.BatchDepositTransferRequestDTO;
import org.example.transaction.api.write.dto.BatchDepositTransferResponseDTO;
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
import org.axonframework.queryhandling.QueryGateway;
import reactor.core.publisher.Mono;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository repository;
    private final CoreService coreService;
    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;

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

        return Mono.using(
                () -> queryGateway.subscriptionQuery(new GetTransactionStatusQuery(transactionId),
                        Transaction.class, BatchDepositTransferResponseDTO.class),
                subscription -> Mono.fromFuture(commandGateway.send(command))
                        .then(subscription.updates().next()),
                subscription -> subscription.close()
        ).timeout(Duration.ofSeconds(25))
                .switchIfEmpty(Mono.fromSupplier(this::mapError))
                .onErrorResume(error -> Mono.just(mapError()))
                .toFuture();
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
                .orElseThrow(() -> new RuntimeException("تراکنش پیدا نشد"));
    }

    private BatchDepositTransferResponseDTO mapError() {

        BatchDepositTransferResponseDTO.Status status =
                BatchDepositTransferResponseDTO.Status.builder()
                        .code("500")
                        .message("FAILED")
                        .description("خطا در ارتباط با سرویس")
                        .build();

        return BatchDepositTransferResponseDTO.builder()
                .status(status)
                .meta(null)
                .result(null)
                .build();
    }
}

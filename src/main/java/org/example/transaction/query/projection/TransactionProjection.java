package org.example.transaction.query.projection;

import org.example.transaction.domain.event.BatchDepositTransferedEvent;
import org.example.transaction.domain.event.PolTransferredEvent;
import org.example.transaction.domain.event.SatnaTransferredEvent;
import org.example.transaction.domain.event.TransactionStateUpdatedEvent;
import org.example.transaction.domain.model.TransactionResponseStatus;
import org.example.transaction.domain.model.TransactionType;
import org.example.transaction.query.model.Transaction;
import org.example.transaction.query.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

@Component
@ProcessingGroup("transaction-projections")
@RequiredArgsConstructor
@Slf4j
public class TransactionProjection {

    private final TransactionRepository transactionRepository;

    @EventHandler
    public void on(BatchDepositTransferedEvent event) {
        log.info("[Projection] BatchDepositTransferedEvent txId={}", event.getTransactionId());

        LocalDateTime when = parseIsoDate(event.getTransactionDate());

        Transaction tx = Transaction.builder()
                .id(UUID.randomUUID())
                .transactionId(event.getTransactionId())
                .transactionCode(event.getTransactionCode())
                .transactionDate(when)
                .amount(event.getSourceAmount())
                .type(TransactionType.ACCOUNT_TRANSFER)
                .status(Optional.ofNullable(event.getTransactionResponseStatus()).orElse(TransactionResponseStatus.REQUESTED))
                .build();

        transactionRepository.save(tx);
    }

    @EventHandler
    public void on(SatnaTransferredEvent event) {
        log.info("[Projection] SatnaTransferredEvent txId={}", event.getTransactionId());

        LocalDateTime when = parseIsoDate(event.getTransactionDate());
        String title = String.format("%s %s",
                event.getReceiverName() != null ? event.getReceiverName() : "",
                event.getReceiverLastName() != null ? event.getReceiverLastName() : "").trim();

        Transaction tx = Transaction.builder()
                .id(UUID.randomUUID())
                .transactionId(event.getTransactionId())
                .transactionCode(event.getTransactionCode())
                .transactionDate(when)
                .amount(event.getAmount())
                .destinationTitle(title.isEmpty() ? null : title)
                .type(TransactionType.SATNA)
                .status(Optional.ofNullable(event.getTransactionResponseStatus()).orElse(TransactionResponseStatus.REQUESTED))
                .build();

        transactionRepository.save(tx);
    }

    @EventHandler
    public void on(PolTransferredEvent event) {
        log.info("[Projection] PolTransferredEvent txId={}", event.getTransactionId());

        // POL events currently do not carry ISO date/time; omit when for now
        Transaction tx = Transaction.builder()
                .id(UUID.randomUUID())
                .transactionId(event.getTransactionId())
                .amount(event.getAmount())
                .destination(event.getDestIban())
                .destinationTitle(event.getCreditorFullName())
                .type(TransactionType.POL)
                .status(Optional.ofNullable(event.getTransactionResponseStatus()).orElse(TransactionResponseStatus.REQUESTED))
                .build();

        transactionRepository.save(tx);
    }

    @EventHandler
    public void on(TransactionStateUpdatedEvent event) {
        log.info("[Projection] TransactionStateUpdatedEvent txId={} status={}", event.getTransactionId(), event.getTransactionResponseStatus());

        transactionRepository.findByTransactionId(event.getTransactionId())
                .ifPresent(tx -> {
                    tx.setStatus(event.getTransactionResponseStatus());
                    transactionRepository.save(tx);
                });
    }

    private LocalDateTime parseIsoDate(String iso) {
        if (iso == null) {
            return LocalDateTime.now();
        }
        try {
            return ZonedDateTime.parse(iso, DateTimeFormatter.ISO_DATE_TIME).toLocalDateTime();
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }
}




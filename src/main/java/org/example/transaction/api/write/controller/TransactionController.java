package org.example.transaction.api.write.controller;

import org.example.transaction.api.write.dto.BatchDepositTransferRequestDTO;
import org.example.transaction.api.write.dto.BatchDepositTransferResponseDTO;
import org.example.transaction.application.service.TransactionService;
import org.example.transaction.integration.client.core.dto.CoreBatchDepositTransferRequestDTO;
import org.example.transaction.integration.client.core.dto.CoreBatchDepositTransferResponseDTO;
import org.example.transaction.query.model.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/deposit/batch")
//    public CompletableFuture<ResponseEntity<CoreBatchDepositTransferResponseDTO>> batchTransfer(
    public CompletableFuture<ResponseEntity<BatchDepositTransferResponseDTO>> batchTransfer(
                    @RequestBody BatchDepositTransferRequestDTO request) {

        return transactionService.startBatchTransfer(request)
                .thenApply(ResponseEntity::ok);
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<Transaction> getTransaction(@PathVariable String transactionId) {
        return ResponseEntity.ok(transactionService.getTransaction(transactionId));
    }
}

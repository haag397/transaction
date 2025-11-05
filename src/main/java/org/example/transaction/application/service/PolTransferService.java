package org.example.transaction.application.service;

import org.example.transaction.api.write.dto.PolTransferRequestDTO;
import org.example.transaction.api.write.dto.PolTransferResponseDTO;
import org.example.transaction.application.command.PolTransferCommand;
import org.example.transaction.integration.client.core.dto.CorePolTransferRequestDTO;
import org.example.transaction.integration.client.core.dto.CorePolTransferResponseDTO;
import org.example.transaction.integration.client.core.service.CoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.example.transaction.utills.TransactionIdGenerator;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PolTransferService {

    private final CommandGateway commandGateway;
    private final CoreService coreService;

    public PolTransferResponseDTO createPonTransfer(PolTransferRequestDTO request) {
        String transactionId = request.getTransactionId();
        if (transactionId == null || transactionId.isBlank()) {
            transactionId = TransactionIdGenerator.generate();
        }

        Boolean withOutInquiry = request.getWithOutInquiry() != null ? request.getWithOutInquiry() : Boolean.FALSE;

        CorePolTransferRequestDTO coreRequest = CorePolTransferRequestDTO.builder()
                .identifier(request.getIdentifier())
                .transactionId(transactionId)
                .identifierType(request.getIdentifierType())
                .customerNumber(request.getCustomerNumber())
                .amount(request.getAmount())
                .destIban(request.getDestIban())
                .terminalType(request.getTerminalType())
                .description(request.getDescription())
                .purposeCode(request.getPurposeCode())
                .withOutInquiry(withOutInquiry)
                .creditorFullName(request.getCreditorFullName())
                .paymentId(request.getPaymentId())
                .effectiveDate(request.getEffectiveDate())
                .build();

        CorePolTransferResponseDTO coreResponse = coreService.polTransfer(coreRequest);

        if (coreResponse == null) {
            throw new RuntimeException("Failed to process PON transfer");
        }

        PolTransferCommand command = new PolTransferCommand(
                transactionId,
                request.getIdentifier(),
                request.getIdentifierType(),
                request.getCustomerNumber(),
                request.getAmount(),
                request.getDestIban(),
                request.getTerminalType(),
                request.getDescription(),
                request.getPurposeCode(),
                request.getWithOutInquiry(),
                request.getCreditorFullName(),
                request.getPaymentId(),
                request.getEffectiveDate(),
                coreResponse.getReferenceNumber()
        );

        commandGateway.sendAndWait(command);

        log.info("PON transfer initiated successfully for transactionId: {}", transactionId);

        return PolTransferResponseDTO.builder()
                .referenceNumber(coreResponse.getReferenceNumber())
                .build();
    }
}


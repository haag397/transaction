package org.example.transaction.integration.client.core.service;

import org.example.transaction.integration.client.core.dto.CoreBatchDepositTransferRequestDTO;
import org.example.transaction.integration.client.core.dto.CoreBatchDepositTransferResponseDTO;

public interface CoreService {
    CoreBatchDepositTransferResponseDTO batchDepositTransfer(CoreBatchDepositTransferRequestDTO request);
}

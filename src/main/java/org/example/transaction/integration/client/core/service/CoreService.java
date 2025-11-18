package org.example.transaction.integration.client.core.service;

import org.example.transaction.api.write.dto.BatchDepositTransferResponseDTO;
import org.example.transaction.integration.client.core.dto.*;

public interface CoreService {
//    CoreBatchDepositTransferResponseDTO batchDepositTransfer(CoreBatchDepositTransferRequestDTO request);
//    CoreTransactionInquiryResponseDTO transactionInquiry(String transactionId);
    BatchDepositTransferResponseDTO batchDepositTransfer(CoreBatchDepositTransferRequestDTO request);
    BatchDepositTransferResponseDTO transactionInquiry(String transactionId);
    CoreSatnaTransferResponseDTO satnaTransfer(CoreSatnaTransferRequestDTO request);
    CorePolTransferResponseDTO polTransfer(CorePolTransferRequestDTO request);
    CoreDepositAccountHoldersResponseDTO depositAccountHolders(String depositNumber);
}

package org.example.transaction.integration.client.core.service;

import org.example.transaction.integration.client.core.dto.CoreBatchDepositTransferRequestDTO;
import org.example.transaction.integration.client.core.dto.CoreBatchDepositTransferResponseDTO;
import org.example.transaction.integration.client.core.dto.CorePolTransferRequestDTO;
import org.example.transaction.integration.client.core.dto.CorePolTransferResponseDTO;
import org.example.transaction.integration.client.core.dto.CoreSatnaTransferRequestDTO;
import org.example.transaction.integration.client.core.dto.CoreSatnaTransferResponseDTO;
import org.example.transaction.integration.client.core.dto.CoreTransactionInquiryRequestDTO;
import org.example.transaction.integration.client.core.dto.CoreTransactionInquiryResponseDTO;

public interface CoreService {
    CoreBatchDepositTransferResponseDTO batchDepositTransfer(CoreBatchDepositTransferRequestDTO request);
    CoreTransactionInquiryResponseDTO transactionInquiry(CoreTransactionInquiryRequestDTO request);
    CoreSatnaTransferResponseDTO satnaTransfer(CoreSatnaTransferRequestDTO request);
    CorePolTransferResponseDTO polTransfer(CorePolTransferRequestDTO request);
}

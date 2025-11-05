package org.example.transaction.integration.client.core;

import org.example.transaction.integration.client.core.dto.CoreBatchDepositTransferRequestDTO;
import org.example.transaction.integration.client.core.dto.CoreBatchDepositTransferResponseDTO;
import org.example.transaction.integration.client.core.dto.CorePolTransferRequestDTO;
import org.example.transaction.integration.client.core.dto.CorePolTransferResponseDTO;
import org.example.transaction.integration.client.core.dto.CoreSatnaTransferRequestDTO;
import org.example.transaction.integration.client.core.dto.CoreSatnaTransferResponseDTO;
import org.example.transaction.integration.client.core.dto.CoreTransactionInquiryRequestDTO;
import org.example.transaction.integration.client.core.dto.CoreTransactionInquiryResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "core-client", url = "http://localhost:8290/api/corebanking/payment/v1.0")
public interface CoreClient {
    @PostMapping("/accounts/transfer")
    CoreBatchDepositTransferResponseDTO batchDepositTransfer(@RequestBody CoreBatchDepositTransferRequestDTO request);
    
    @GetMapping("/transaction/{transactionId}")
    CoreTransactionInquiryResponseDTO transactionInquiry(@RequestBody CoreTransactionInquiryRequestDTO request);
    
    @PostMapping("/satna")
    CoreSatnaTransferResponseDTO satnaTransfer(@RequestBody CoreSatnaTransferRequestDTO request);

    @PostMapping("/pon")
    CorePolTransferResponseDTO polTransfer(@RequestBody CorePolTransferRequestDTO request);
}

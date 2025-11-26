package org.example.transaction.integration.client.core;

import org.example.transaction.api.write.dto.BatchDepositTransferResponseDTO;
//import org.example.transaction.integration.client.core.config.CoreClientConfig;
import org.example.transaction.integration.client.core.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "core-client", url = "http://localhost:8290/api/corebanking")
//@FeignClient(name = "core-client", url = "http://localhost:8290/api/corebanking")

public interface CoreClient {
    @PostMapping("/payment/v1.0/accounts/transfer")
    BatchDepositTransferResponseDTO batchDepositTransfer(@RequestBody CoreBatchDepositTransferRequestDTO request);

    @GetMapping("/payment/v1.0/transaction/{transactionId}")
//    CoreTransactionInquiryResponseDTO transactionInquiry(@PathVariable String transactionId);
    BatchDepositTransferResponseDTO transactionInquiry(@PathVariable String transactionId);

    @GetMapping("/deposits/v1.0/holders/{depositNumber}")
    CoreDepositAccountHoldersResponseDTO depositAccountHolders(@PathVariable String depositNumber);
    
    @PostMapping("/payment/v1.0/satna")
    CoreSatnaTransferResponseDTO satnaTransfer(@RequestBody CoreSatnaTransferRequestDTO request);

    @PostMapping("/payment/v1.0/pol")
    CorePolTransferResponseDTO polTransfer(@RequestBody CorePolTransferRequestDTO request);
}

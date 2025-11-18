package org.example.transaction.integration.client.core.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import org.example.common.exception.CustomBusinessException;
import org.example.transaction.api.write.dto.BatchDepositTransferResponseDTO;
import org.example.transaction.integration.client.core.CoreClient;
import org.example.transaction.integration.client.core.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CoreServiceImpl implements CoreService {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private final CoreClient coreClient;

    @Override
//    public CoreBatchDepositTransferResponseDTO batchDepositTransfer(CoreBatchDepositTransferRequestDTO request) {
    public BatchDepositTransferResponseDTO batchDepositTransfer(CoreBatchDepositTransferRequestDTO request) {

            try {
            return coreClient.batchDepositTransfer(request);
        } catch (FeignException feignException) {
            handleFeignException(feignException, "خطا در فراخوانی سرویس انتقال وجه حساب به حساب گروهی");
        }
        return null;
    }

    @Override
//    public CoreTransactionInquiryResponseDTO transactionInquiry(String transactionId) {
    public BatchDepositTransferResponseDTO transactionInquiry(String transactionId) {

            try {
            return coreClient.transactionInquiry(transactionId);
        } catch (FeignException feignException) {
            handleFeignException(feignException, "خطا در فراخوانی سرویس استعلام تراکنش");
        }
        return null;
    }

    @Override
    public CoreSatnaTransferResponseDTO satnaTransfer(CoreSatnaTransferRequestDTO request) {
        try {
            return coreClient.satnaTransfer(request);
        } catch (FeignException feignException) {
            handleFeignException(feignException, "خطا در فراخوانی سرویس انتقال وجه ساتنا");
        }
        return null;
    }

    @Override
    public CorePolTransferResponseDTO polTransfer(CorePolTransferRequestDTO request) {
        try {
            return coreClient.polTransfer(request);
        } catch (FeignException feignException) {
            handleFeignException(feignException, "خطا در فراخوانی سرویس انتقال وجه پل");
        }
        return null;
    }

    @Override
    public CoreDepositAccountHoldersResponseDTO depositAccountHolders(String depositNumber) {
        try {
            return coreClient.depositAccountHolders(depositNumber);
        } catch (FeignException feignException) {
            handleFeignException(feignException, "خطا در فراخوانی سرویس استعلام اطلاعات دارندگان حساب");
        }
        return null;
    }

    private void handleFeignException(FeignException feignException, String defaultMessage) {
        String responseBody = feignException.contentUTF8();
        int httpStatus = feignException.status();

        if (httpStatus >= 500 && httpStatus < 600) {
            throw new RuntimeException(defaultMessage);
        }

        String message;
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            message = root.path("result").path("status").path("message").asText(defaultMessage);
        } catch (Exception parseException) {
            message = defaultMessage;
        }

        throw new CustomBusinessException(message);
    }
}

package org.example.transaction.integration.client.core.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoreBatchDepositTransferResponseDTO {
    String transactionDate;
    String transactionId;
    String transactionCode;
}

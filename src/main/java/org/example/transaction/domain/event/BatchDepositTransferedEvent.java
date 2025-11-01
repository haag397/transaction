package org.example.transaction.domain.event;

import org.example.transaction.domain.model.BatchDepositTransferStatus;
import lombok.Value;

@Value
public class BatchDepositTransferedEvent {
    String transactionDate;
    String transactionId;
    String transactionCode;
    BatchDepositTransferStatus batchDepositTransferStatus;
}

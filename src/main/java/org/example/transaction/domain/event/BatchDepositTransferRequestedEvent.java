package org.example.transaction.domain.event;

import org.example.transaction.domain.model.TransactionSubType;
import org.example.transaction.domain.model.TransactionType;
import lombok.*;

import java.util.Map;
import java.util.UUID;

@Getter
@AllArgsConstructor
//@NoArgsConstructor
@Builder
@Value
public class BatchDepositTransferRequestedEvent {
    String transactionId;
    UUID id;
    String source;
    String sourceTitle;
    String destination;
    String destinationTitle;
    Long amount;
    String description;
    String sourceDescription;
    String extraDescription;
    String reason;
    Map<String, Object> extraInformation;
    TransactionType type;
    TransactionSubType subType;
}

package org.example.transaction.query.model;

import org.example.transaction.domain.model.BatchDepositTransferStatus;
import org.example.transaction.domain.model.TransactionResponseStatus;
import org.example.transaction.integration.client.core.dto.CreditorDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "\"BatchDepositTransferRequest\"")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchDepositTransferRequest {
    @Id
    @Column(nullable = false)
    private UUID id;

    private String transactionId;
    private String transferBillNumber;
    private String sourceAccount;
    private String documentItemType;
    private Long sourceAmount;
    private String sourceComment;
    private String branchCode;

    @Column(name = "creditors", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private List<CreditorDTO> creditors;

    private Boolean isSuccess;
    private LocalDateTime transactionDate;
    private String transactionCode;
    @Enumerated(EnumType.STRING)
    @Column(name = "batchDepositTransferStatus", nullable = false, length = 16)
    private BatchDepositTransferStatus batchDepositTransferStatus;
    private TransactionResponseStatus transactionResponseStatus;
}

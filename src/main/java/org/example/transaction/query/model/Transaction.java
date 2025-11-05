package org.example.transaction.query.model;

import org.example.transaction.domain.model.DetailType;
import org.example.transaction.domain.model.TransactionResponseStatus;
import org.example.transaction.domain.model.TransactionSubType;
import org.example.transaction.domain.model.TransactionType;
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
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "\"Transaction\"")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {
    @Id
    @Column(name = "id", updatable = false, nullable = false, unique = true)
    private UUID id;

    private String transactionId;
    private String source; //source deposit card paya:sheba number deposit number
    private String destination;//dest deposit card paya:sheba number deposit number
    private String destinationTitle;//receiver name
    private Long amount;

    private String description;
    private String sourceDescription;
    private String extraDescription;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> extraInformation;

    private String destinationAccount;
//    @Column(name = "destination_accounts", columnDefinition = "jsonb")
//    @JdbcTypeCode(SqlTypes.JSON)
//    private List<String> destinationAccount;
    private Long destinationAmount;
    private String destinationComment;

    private TransactionResponseStatus status;

    private TransactionType type; //paya satna pol card to cart account_transfer
    private TransactionSubType subType; // category of transaction like safte charge

    private DetailType detail; //reason
    private String senderReturnDepositNumber; //شماره سپرده بازگشت وجه
    private String transactionChannelType;//INTERNET MOBILE TELLER TELEPHONE

    private LocalDateTime transactionDate;
    private String transactionCode;
}

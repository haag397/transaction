package org.example.transaction.query.repository;

import org.example.transaction.query.model.BatchDepositTransferRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BatchDepositTransferRepository extends JpaRepository<BatchDepositTransferRequest, UUID> {

}
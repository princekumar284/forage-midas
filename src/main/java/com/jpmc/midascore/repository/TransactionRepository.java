package com.jpmc.midascore.repository;

import com.jpmc.midascore.entity.TransactionRecord;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface TransactionRepository extends CrudRepository<TransactionRecord, Long> {
    List<TransactionRecord> findBySender_IdOrRecipient_IdOrderByCreatedAtDesc(Long senderId, Long recipientId);
    TransactionRecord findById(long id);
}
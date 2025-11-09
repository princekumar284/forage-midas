package com.jpmc.midascore.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.TransactionRepository;
import com.jpmc.midascore.repository.UserRepository;

@Service
public class TransactionService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final IncentiveService incentiveService;

    public TransactionService(UserRepository userRepository, TransactionRepository transactionRepository, IncentiveService incentiveService) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.incentiveService = incentiveService;
    }

    @Transactional
    public TransactionRecord processTransaction(Transaction transaction) {
        UserRecord sender = userRepository.findById(transaction.getSenderId());
        UserRecord recipient = userRepository.findById(transaction.getRecipientId());

        if (sender == null || recipient == null) {
            throw new IllegalArgumentException("Sender or recipient not found");
        }

        if (sender.getBalance() < transaction.getAmount()) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        // Get incentive amount from the API
        Incentive incentive = incentiveService.getIncentive(transaction);
        double incentiveAmount = incentive.getAmount();

        TransactionRecord record = new TransactionRecord(sender, recipient, transaction.getAmount(), incentiveAmount);
        
        // Update balances - sender loses the transaction amount, recipient gets transaction amount + incentive
        sender.setBalance(sender.getBalance() - transaction.getAmount());
        recipient.setBalance((float)(recipient.getBalance() + transaction.getAmount() + incentiveAmount));
        
        // Save updated user records
        userRepository.save(sender);
        userRepository.save(recipient);
        
        // Update transaction status
        record.setStatus("COMPLETED");
        
        return transactionRepository.save(record);
    }

    public TransactionRecord getTransaction(long id) {
        return transactionRepository.findById(id);
    }
}
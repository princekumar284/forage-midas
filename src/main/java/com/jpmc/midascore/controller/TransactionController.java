package com.jpmc.midascore.controller;

import com.jpmc.midascore.dto.ApiResponse;
import com.jpmc.midascore.dto.TransactionDTO;
import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.repository.TransactionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionRepository transactionRepository;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public TransactionController(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<ApiResponse<TransactionDTO>> getTransaction(@PathVariable Long transactionId) {
        TransactionRecord transaction = transactionRepository.findById(transactionId.longValue());
        if (transaction == null) {
            return ResponseEntity.notFound().build();
        }

        TransactionDTO dto = new TransactionDTO(
            transaction.getId(),
            transaction.getSender().getId(),
            transaction.getRecipient().getId(),
            transaction.getAmount(),
            transaction.getStatus(),
            transaction.getCreatedAt().format(DATE_FORMATTER)
        );

        return ResponseEntity.ok(new ApiResponse<>("success", "Transaction found", dto));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> getUserTransactions(@PathVariable Long userId) {
        List<TransactionRecord> transactions = transactionRepository.findBySender_IdOrRecipient_IdOrderByCreatedAtDesc(userId, userId);
        
        List<TransactionDTO> dtos = transactions.stream()
            .map(t -> new TransactionDTO(
                t.getId(),
                t.getSender().getId(),
                t.getRecipient().getId(),
                t.getAmount(),
                t.getStatus(),
                t.getCreatedAt().format(DATE_FORMATTER)
            ))
            .collect(Collectors.toList());

        return ResponseEntity.ok(new ApiResponse<>("success", "Transactions retrieved successfully", dtos));
    }
}
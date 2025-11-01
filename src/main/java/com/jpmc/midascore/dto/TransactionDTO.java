package com.jpmc.midascore.dto;

public class TransactionDTO {
    private Long id;
    private Long senderId;
    private Long recipientId;
    private float amount;
    private String status;
    private String createdAt;

    public TransactionDTO(Long id, Long senderId, Long recipientId, float amount, String status, String createdAt) {
        this.id = id;
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters
    public Long getId() { return id; }
    public Long getSenderId() { return senderId; }
    public Long getRecipientId() { return recipientId; }
    public float getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
}
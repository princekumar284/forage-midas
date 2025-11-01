package com.jpmc.midascore.dto;

public class BalanceDTO {
    private Long userId;
    private String userName;
    private float balance;

    public BalanceDTO(Long userId, String userName, float balance) {
        this.userId = userId;
        this.userName = userName;
        this.balance = balance;
    }

    // Getters
    public Long getUserId() { return userId; }
    public String getUserName() { return userName; }
    public float getBalance() { return balance; }
}
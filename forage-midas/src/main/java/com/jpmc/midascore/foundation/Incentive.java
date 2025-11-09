package com.jpmc.midascore.foundation;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Incentive {
    @JsonProperty("amount")
    private double amount;

    public Incentive() {}

    public Incentive(double amount) {
        this.amount = amount;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    @Override
    public String toString() {
        return "Incentive{" +
                "amount=" + amount +
                '}';
    }
}

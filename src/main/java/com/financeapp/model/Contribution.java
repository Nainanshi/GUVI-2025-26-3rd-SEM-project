package com.financeapp.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Contribution {
    private int id;
    private int goalId;
    private BigDecimal amount;
    private String note;
    private LocalDateTime createdAt;

    public Contribution() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getGoalId() { return goalId; }
    public void setGoalId(int goalId) { this.goalId = goalId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
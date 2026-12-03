package com.example.lepauzecafepos.model;

public class CashMovement {
    private String id;
    private String type; // "Cash in", "Cash out", "Expense"
    private double amount;
    private String note;
    private long timestampMillis;
    private String cashierName;

    public CashMovement() {
    }

    public CashMovement(String id, String type, double amount, String note, long timestampMillis, String cashierName) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.note = note != null ? note : "";
        this.timestampMillis = timestampMillis;
        this.cashierName = cashierName != null ? cashierName : "Admin";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public long getTimestampMillis() {
        return timestampMillis;
    }

    public void setTimestampMillis(long timestampMillis) {
        this.timestampMillis = timestampMillis;
    }

    public String getCashierName() {
        return cashierName;
    }

    public void setCashierName(String cashierName) {
        this.cashierName = cashierName;
    }
}

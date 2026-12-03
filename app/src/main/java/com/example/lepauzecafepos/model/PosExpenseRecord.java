package com.example.lepauzecafepos.model;

public class PosExpenseRecord {
    private String id;
    private String title;
    private String category;
    private double amount;
    private long timestampMillis;
    private String cashierName;
    private String note;

    public PosExpenseRecord() {
    }

    public PosExpenseRecord(String id, String title, String category, double amount, long timestampMillis, String cashierName, String note) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.timestampMillis = timestampMillis;
        this.cashierName = cashierName;
        this.note = note;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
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

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}

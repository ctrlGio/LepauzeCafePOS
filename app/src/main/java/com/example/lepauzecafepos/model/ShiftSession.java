package com.example.lepauzecafepos.model;

public class ShiftSession {
    public String cashierName;
    public String cashierRole;
    public boolean isActive;
    public long startedAtMillis;
    public long endedAtMillis;
    public double openingCash;
    public double currentSales;
    public int transactionCount;
    public double cashSales;
    public double cashIn;
    public double cashOut;
    public double expenses;

    public ShiftSession() {
    }

    public ShiftSession(String cashierName,
                        String cashierRole,
                        boolean isActive,
                        long startedAtMillis,
                        double openingCash) {
        this.cashierName = cashierName;
        this.cashierRole = cashierRole;
        this.isActive = isActive;
        this.startedAtMillis = startedAtMillis;
        this.openingCash = openingCash;
        this.currentSales = 0.0;
        this.transactionCount = 0;
        this.cashSales = 0.0;
        this.cashIn = 0.0;
        this.cashOut = 0.0;
        this.expenses = 0.0;
    }

    public double getExpectedCashInDrawer() {
        return openingCash + cashSales + cashIn - cashOut - expenses;
    }

    public void recordSale(double amount, boolean isCash) {
        this.currentSales += amount;
        this.transactionCount += 1;
        if (isCash) {
            this.cashSales += amount;
        }
    }
}
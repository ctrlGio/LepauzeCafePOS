package com.example.lepauzecafepos;

import com.example.lepauzecafepos.model.CashMovement;
import com.example.lepauzecafepos.model.CashierUser;
import com.example.lepauzecafepos.model.Order;
import com.example.lepauzecafepos.model.PosExpenseRecord;
import com.example.lepauzecafepos.model.ShiftSession;

import java.util.ArrayList;
import java.util.List;

public class PosStorageManager {
    private static PosStorageManager instance;

    private final List<Order> orders = new ArrayList<>();
    private final List<PosExpenseRecord> expenses = new ArrayList<>();
    private final List<CashMovement> cashMovements = new ArrayList<>();
    private final List<CashierUser> users = new ArrayList<>();
    private ShiftSession activeShift;

    private PosStorageManager() {
        // Initialize default sample users if empty
        if (users.isEmpty()) {
            users.add(new CashierUser("1", "Gio", "Admin", "123456"));
            users.add(new CashierUser("2", "Harvey", "Barista", "654321"));
        }

        // Initialize sample active shift
        long now = System.currentTimeMillis();
        long startedAt = now - (2 * 60 * 60 * 1000L);
        activeShift = new ShiftSession("Gio", "Admin", true, startedAt, 0.00);
        activeShift.currentSales = 7376.50;
        activeShift.transactionCount = 23;
        activeShift.cashSales = 4253.00;
    }

    public static synchronized PosStorageManager getInstance() {
        if (instance == null) {
            instance = new PosStorageManager();
        }
        return instance;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void addOrder(Order order) {
        if (order != null) {
            orders.add(0, order);
            if (activeShift != null && activeShift.isActive) {
                activeShift.recordSale(order.getTotalAmount(), "Cash".equalsIgnoreCase(order.getPaymentMethod()));
            }
        }
    }

    public List<PosExpenseRecord> getExpenses() {
        return expenses;
    }

    public void addExpense(PosExpenseRecord expense) {
        if (expense != null) {
            expenses.add(0, expense);
            if (activeShift != null && activeShift.isActive) {
                activeShift.expenses += expense.getAmount();
            }
        }
    }

    public List<CashMovement> getCashMovements() {
        return cashMovements;
    }

    public void addCashMovement(CashMovement movement) {
        if (movement != null) {
            cashMovements.add(0, movement);
            if (activeShift != null && activeShift.isActive) {
                if ("Cash in".equalsIgnoreCase(movement.getType())) {
                    activeShift.cashIn += movement.getAmount();
                } else if ("Cash out".equalsIgnoreCase(movement.getType())) {
                    activeShift.cashOut += movement.getAmount();
                }
            }
        }
    }

    public List<CashierUser> getUsers() {
        return users;
    }

    public void updateUserPinByName(String name, String newPin) {
        if (name == null || newPin == null) return;
        for (CashierUser u : users) {
            if (u != null && name.equalsIgnoreCase(u.getName())) {
                u.setPin(newPin);
                break;
            }
        }
    }

    public ShiftSession getActiveShift() {
        return activeShift;
    }

    public void setActiveShift(ShiftSession activeShift) {
        this.activeShift = activeShift;
    }

    public boolean hasActiveShift() {
        return activeShift != null && activeShift.isActive;
    }
}

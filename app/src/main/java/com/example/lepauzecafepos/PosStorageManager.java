package com.example.lepauzecafepos;

import com.example.lepauzecafepos.model.CashMovement;
import com.example.lepauzecafepos.model.CashierUser;
import com.example.lepauzecafepos.model.CustomizationGroup;
import com.example.lepauzecafepos.model.Order;
import com.example.lepauzecafepos.model.PosExpenseRecord;
import com.example.lepauzecafepos.model.Product;
import com.example.lepauzecafepos.model.ShiftSession;

import java.util.ArrayList;
import java.util.List;

public class PosStorageManager {
    private static PosStorageManager instance;

    private final List<Order> orders = new ArrayList<>();
    private final List<PosExpenseRecord> expenses = new ArrayList<>();
    private final List<CashMovement> cashMovements = new ArrayList<>();
    private final List<CashierUser> users = new ArrayList<>();
    private final List<Product> products = new ArrayList<>();
    private final List<String> categories = new ArrayList<>();
    private final List<CustomizationGroup> customizations = new ArrayList<>();
    private final List<ShiftSession> shiftLogs = new ArrayList<>();
    private ShiftSession activeShift;

    private PosStorageManager() {
        // Initialize default sample users if empty
        if (users.isEmpty()) {
            users.add(new CashierUser("1", "Gio", "Admin", "123456"));
            users.add(new CashierUser("2", "Harvey", "Barista", "654321"));
        }

        // Default categories
        categories.add("Coffee");
        categories.add("Pastries");
        categories.add("Non-coffee");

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

    public List<Product> getProducts() {
        return products;
    }

    public void addProduct(Product p) {
        if (p != null) {
            products.add(p);
        }
    }

    public List<String> getCategories() {
        return categories;
    }

    public void addCategory(String category) {
        if (category != null && !category.trim().isEmpty()) {
            String trimmed = category.trim();
            for (String c : categories) {
                if (c.equalsIgnoreCase(trimmed)) return;
            }
            categories.add(trimmed);
        }
    }

    public List<CustomizationGroup> getCustomizations() {
        return customizations;
    }

    public void addCustomization(CustomizationGroup cg) {
        if (cg != null) {
            customizations.add(cg);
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

    public List<ShiftSession> getShiftLogs() {
        return shiftLogs;
    }

    public void logClosedShift(ShiftSession shift) {
        if (shift != null) {
            shift.isActive = false;
            shift.endedAtMillis = System.currentTimeMillis();
            shiftLogs.add(0, shift);
            if (activeShift == shift) {
                activeShift = null;
            }
        }
    }
}

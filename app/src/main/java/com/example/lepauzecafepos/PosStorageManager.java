package com.example.lepauzecafepos;

import android.util.Log;

import com.example.lepauzecafepos.model.CashMovement;
import com.example.lepauzecafepos.model.CashierUser;
import com.example.lepauzecafepos.model.CustomizationGroup;
import com.example.lepauzecafepos.model.Order;
import com.example.lepauzecafepos.model.PosExpenseRecord;
import com.example.lepauzecafepos.model.Product;
import com.example.lepauzecafepos.model.ShiftSession;
import com.google.firebase.firestore.FirebaseFirestore;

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

        // Fetch products and orders from Firestore
        fetchProductsFromFirestore();
        fetchOrdersFromFirestore();
        listenToOrdersFromFirestore();
    }

    private void fetchOrdersFromFirestore() {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("orders")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (queryDocumentSnapshots != null) {
                            for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                                Order o = doc.toObject(Order.class);
                                if (o != null) {
                                    boolean exists = false;
                                    for (Order existing : orders) {
                                        if (existing.getOrderId() != null && existing.getOrderId().equals(o.getOrderId())) {
                                            exists = true;
                                            break;
                                        }
                                    }
                                    if (!exists) {
                                        orders.add(o);
                                    }
                                }
                            }
                        }
                    })
                    .addOnFailureListener(e -> Log.e("PosStorageManager", "Failed to fetch orders from Firestore", e));
        } catch (Exception e) {
            Log.e("PosStorageManager", "Error in fetchOrdersFromFirestore", e);
        }
    }

    private void listenToOrdersFromFirestore() {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("orders")
                    .addSnapshotListener((value, error) -> {
                        if (error != null) return;
                        if (value != null) {
                            for (com.google.firebase.firestore.DocumentChange dc : value.getDocumentChanges()) {
                                if (dc.getType() == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                                    Order o = dc.getDocument().toObject(Order.class);
                                    if (o != null) {
                                        boolean exists = false;
                                        for (Order existing : orders) {
                                            if (existing.getOrderId() != null && existing.getOrderId().equals(o.getOrderId())) {
                                                exists = true;
                                                break;
                                            }
                                        }
                                        if (!exists) {
                                            orders.add(0, o);
                                        }
                                    }
                                }
                            }
                        }
                    });
        } catch (Exception ignored) {}
    }

    private void fetchProductsFromFirestore() {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("products")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (queryDocumentSnapshots != null) {
                            for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                                Product p = doc.toObject(Product.class);
                                if (p != null) {
                                    boolean exists = false;
                                    for (Product existing : products) {
                                        if (existing.getId() != null && existing.getId().equals(p.getId())) {
                                            exists = true;
                                            break;
                                        }
                                    }
                                    if (!exists) {
                                        products.add(p);
                                    }
                                }
                            }
                        }
                    })
                    .addOnFailureListener(e -> Log.e("PosStorageManager", "Failed to fetch products from Firestore", e));
        } catch (Exception e) {
            Log.e("PosStorageManager", "Error in fetchProductsFromFirestore", e);
        }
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
            // Sync to Firebase Firestore
            try {
                FirebaseFirestore db = FirebaseFirestore.getInstance();
                db.collection("orders").document(order.getOrderId()).set(order)
                        .addOnSuccessListener(aVoid -> Log.d("PosStorageManager", "Order synced to Firestore: " + order.getOrderId()))
                        .addOnFailureListener(e -> Log.e("PosStorageManager", "Failed to sync order to Firestore", e));
            } catch (Exception e) {
                Log.e("PosStorageManager", "Error accessing Firestore", e);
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
            boolean alreadyExists = false;
            for (Product existing : products) {
                if (existing.getId() != null && existing.getId().equals(p.getId())) {
                    alreadyExists = true;
                    break;
                }
            }
            if (!alreadyExists) {
                products.add(p);
            }
            // Sync to Firebase Firestore
            try {
                FirebaseFirestore db = FirebaseFirestore.getInstance();
                db.collection("products").document(p.getId()).set(p)
                        .addOnSuccessListener(aVoid -> Log.d("PosStorageManager", "Product synced to Firestore: " + p.getName()))
                        .addOnFailureListener(e -> Log.e("PosStorageManager", "Failed to sync product to Firestore", e));
            } catch (Exception e) {
                Log.e("PosStorageManager", "Error accessing Firestore", e);
            }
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

package com.example.lepauzecafepos.model;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Order {
    private String orderId;
    private long createdAtMillis;
    private String customerName;
    private String menuSummary;
    private String orderType;
    private String paymentMethod;
    private String status;
    private int totalQuantity;
    private double subtotal;
    private double totalAmount;
    private List<CartItem> items;

    public Order() {
        this.items = new ArrayList<>();
        this.status = "Completed";
        this.paymentMethod = "Cash";
    }

    public Order(String orderId,
                 long createdAtMillis,
                 String customerName,
                 String menuSummary,
                 String orderType,
                 int totalQuantity,
                 double totalAmount) {
        this.orderId = orderId;
        this.createdAtMillis = createdAtMillis;
        this.customerName = customerName;
        this.menuSummary = menuSummary;
        this.orderType = orderType;
        this.totalQuantity = totalQuantity;
        this.subtotal = totalAmount;
        this.totalAmount = totalAmount;
        this.paymentMethod = "Cash";
        this.status = "Completed";
        this.items = new ArrayList<>();
    }

    public static Order fromCart(String orderId,
                                 String customerName,
                                 String orderType,
                                 String paymentMethod,
                                 List<CartItem> cartItems) {
        Order order = new Order();
        order.orderId = orderId;
        order.createdAtMillis = System.currentTimeMillis();
        order.customerName = (customerName == null || customerName.trim().isEmpty())
                ? "Walk-in" : customerName.trim();
        order.orderType = (orderType == null || orderType.trim().isEmpty())
                ? "Dine In" : orderType.trim();
        order.paymentMethod = (paymentMethod == null || paymentMethod.trim().isEmpty())
                ? "Cash" : paymentMethod.trim();
        order.status = "Completed";

        List<CartItem> copiedItems = new ArrayList<>();
        StringBuilder namesBuilder = new StringBuilder();
        int qtySum = 0;
        double sum = 0.0;

        if (cartItems != null) {
            for (CartItem item : cartItems) {
                if (item == null || item.getProduct() == null || item.getQuantity() <= 0) continue;
                copiedItems.add(new CartItem(item.getProduct(), item.getQuantity(), item.getNotes()));
                qtySum += item.getQuantity();
                sum += item.getLineSubtotal();

                if (namesBuilder.length() > 0) {
                    namesBuilder.append(", ");
                }
                namesBuilder.append(item.getProduct().getName());
            }
        }

        order.items = copiedItems;
        order.menuSummary = namesBuilder.length() > 0 ? namesBuilder.toString() : "No items";
        order.totalQuantity = qtySum;
        order.subtotal = sum;
        order.totalAmount = sum;
        return order;
    }

    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault());
        return sdf.format(new Date(createdAtMillis));
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public long getCreatedAtMillis() {
        return createdAtMillis;
    }

    public void setCreatedAtMillis(long createdAtMillis) {
        this.createdAtMillis = createdAtMillis;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getMenuSummary() {
        return menuSummary;
    }

    public void setMenuSummary(String menuSummary) {
        this.menuSummary = menuSummary;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }
}
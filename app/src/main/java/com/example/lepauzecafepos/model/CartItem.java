package com.example.lepauzecafepos.model;

public class CartItem {
    private Product product;
    private int quantity;
    private String notes;

    public CartItem() {
    }

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = Math.max(1, quantity);
        this.notes = "";
    }

    public CartItem(Product product, int quantity, String notes) {
        this.product = product;
        this.quantity = Math.max(1, quantity);
        this.notes = notes != null ? notes : "";
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = Math.max(0, quantity);
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes != null ? notes : "";
    }

    public double getLineSubtotal() {
        if (product == null) return 0.0;
        return product.getPrice() * quantity;
    }
}
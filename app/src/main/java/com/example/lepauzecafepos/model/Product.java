package com.example.lepauzecafepos.model;

public class Product {
    private String id;
    private String name;
    private String category;
    private double price;
    private int imageResId;
    private boolean available;

    public Product() {
    }

    public Product(String id, String name, String category, double price, int imageResId, boolean available) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.imageResId = imageResId;
        this.available = available;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getImageResId() {
        return imageResId;
    }

    public void setImageResId(int imageResId) {
        this.imageResId = imageResId;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
package com.example.lepauzecafepos.model;

public class CustomizationOption {
    private String name;
    private double extraPrice;

    public CustomizationOption() {
    }

    public CustomizationOption(String name, double extraPrice) {
        this.name = name;
        this.extraPrice = extraPrice;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getExtraPrice() {
        return extraPrice;
    }

    public void setExtraPrice(double extraPrice) {
        this.extraPrice = extraPrice;
    }
}

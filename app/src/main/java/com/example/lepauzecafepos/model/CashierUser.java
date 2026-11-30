package com.example.lepauzecafepos.model;

public class CashierUser {
    private String id;
    private String name;
    private String role;
    private String pin;
    private boolean active;

    public CashierUser() {
        this.active = true;
    }

    public CashierUser(String id, String name, String role, String pin) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.pin = pin;
        this.active = true;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
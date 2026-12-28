package com.bank.console.model;

public class Customer {
    private final String id;
    private final String name;
    private final String email;

    public Customer(String id, String name, String email) {
        this.id = requireText(id, "Customer ID");
        this.name = requireText(name, "Customer name");
        this.email = requireText(email, "Customer email");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " cannot be empty");
        return value.trim();
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    @Override public String toString() { return name + " (" + id + ") <" + email + ">"; }
}

package com.donation.model;

public class Institution {
    private String name;
    private String description;

    public Institution(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    // ComboBox'ta sadece ismin görünmesi için toString'i eziyoruz
    @Override
    public String toString() {
        return name;
    }
}
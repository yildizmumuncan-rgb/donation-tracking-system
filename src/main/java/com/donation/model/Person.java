package com.donation.model;

public abstract class Person {
    private String name;
    private String phone;
    private String email;

    // --- EKLENEN KISIM: BOŞ CONSTRUCTOR ---
    // JSON kütüphanesi ve miras alma işlemleri için gereklidir.
    public Person() {
    }
    // --------------------------------------

    public Person(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public abstract String getRoleInfo();
}
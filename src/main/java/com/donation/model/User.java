package com.donation.model;

public class User extends Person {

    private String surname;
    private String passwordHash;

    // --- EKLENEN KISIM: BOŞ CONSTRUCTOR ---
    public User() {
        super(); // Person sınıfının boş yapıcısını çağırır
    }
    // --------------------------------------

    public User(String name, String surname, String phone, String email, String passwordHash) {
        super(name, phone, email);
        this.surname = surname;
        this.passwordHash = passwordHash;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    @Override
    public String getRoleInfo() {
        return "Standart Bağışçı Üye";
    }

    @Override
    public String toString() {
        // İsim null gelirse hata vermesin diye kontrol ekleyebiliriz
        String displayName = (getName() != null) ? getName() : "";
        String displaySurname = (surname != null) ? surname : "";
        return displayName + " " + displaySurname + " (" + getEmail() + ")";
    }
}
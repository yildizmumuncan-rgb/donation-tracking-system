package com.donation.model;

import java.time.LocalDate;

/**
 * Donation sınıfı bağış işlemlerini tutar.
 * Constructor Overloading (Aşırı Yükleme) örneği içerir.
 */
public class Donation {
    private String userName;      // Bağış yapanın adı soyadı (Snapshot verisi)
    private String userPhone;
    private String userEmail;
    private String institutionName;
    private double amount;
    private String paymentMethod;
    private String date;

    /**
     * 1. CONSTRUCTOR (Tam Parametreli)
     * Veritabanından veya JSON dosyasından okurken kullanılır.
     * Tarih bellidir.
     */
    public Donation(String userName, String userPhone, String userEmail, String institutionName, double amount, String paymentMethod, String date) {
        this.userName = userName;
        this.userPhone = userPhone;
        this.userEmail = userEmail;
        this.institutionName = institutionName;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.date = date;
    }

    /**
     * 2. CONSTRUCTOR - OVERLOADING (Aşırı Yükleme)
     * Yeni bir bağış oluşturulurken kullanılır.
     * Tarih parametresi almaz, otomatik olarak "BUGÜNÜ" atar.
     */
    public Donation(String userName, String userPhone, String userEmail, String institutionName, double amount, String paymentMethod) {
        // this() anahtar kelimesi ile yukarıdaki ana constructor'ı çağırıyoruz.
        this(userName, userPhone, userEmail, institutionName, amount, paymentMethod, LocalDate.now().toString());
    }

    // --- GETTER ve SETTER Metotları ---

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserPhone() { return userPhone; }
    public void setUserPhone(String userPhone) { this.userPhone = userPhone; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getInstitutionName() { return institutionName; }
    public void setInstitutionName(String institutionName) { this.institutionName = institutionName; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
package com.donation.util;

import com.donation.model.Donation;
import com.donation.model.Institution;
import com.donation.model.User;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * DataStore sınıfı, IDataService arayüzünü uygular (INTERFACE IMPLEMENTATION).
 * Singleton tasarım deseni ile tek bir veri kaynağı sunar.
 */
public class DataStore implements IDataService {

    private static final String USERS_FILE = "users.json";
    private static final String INSTITUTIONS_FILE = "institutions.json";
    private static final String DONATIONS_FILE = "donations.json";

    private static DataStore instance;
    private final Gson gson;

    private List<User> users;
    private List<Institution> institutions;
    private List<Donation> donations;

    private DataStore() {
        // Gson'u PrettyPrinting ile başlatıyoruz ki JSON dosyası okunabilir olsun
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.users = new ArrayList<>();
        this.institutions = new ArrayList<>();
        this.donations = new ArrayList<>();

        loadAllData();

        // Eğer hiç kurum yoksa örnek veriler oluştur (Seed Data)
        if (institutions.isEmpty()) {
            seedInstitutions();
        }
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    // --- INTERFACE METOTLARI (IDataService) ---

    // OVERRIDING: Interface'deki metodu eziyoruz/uyguluyoruz.
    @Override
    public List<User> getUsers() {
        return users;
    }

    @Override
    public List<Donation> getDonations() {
        return donations;
    }

    @Override
    public void addUser(User user) {
        users.add(user);
        saveData(users, USERS_FILE);
    }

    @Override
    public void addDonation(Donation donation) {
        donations.add(donation);
        saveData(donations, DONATIONS_FILE);
    }

    // --- DİĞER METOTLAR ---

    public List<Institution> getInstitutions() {
        return institutions;
    }

    // --- LOAD / SAVE LOGIC ---
    private void loadAllData() {
        this.users = loadList(USERS_FILE, new TypeToken<ArrayList<User>>(){}.getType());
        this.institutions = loadList(INSTITUTIONS_FILE, new TypeToken<ArrayList<Institution>>(){}.getType());
        this.donations = loadList(DONATIONS_FILE, new TypeToken<ArrayList<Donation>>(){}.getType());
    }

    private <T> List<T> loadList(String filename, Type type) {
        File file = new File(filename);
        if (!file.exists()) return new ArrayList<>();

        try (Reader reader = new FileReader(file)) {
            List<T> list = gson.fromJson(reader, type);
            return list != null ? list : new ArrayList<>();
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private void saveData(Object data, String filename) {
        try (Writer writer = new FileWriter(filename)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void seedInstitutions() {
        institutions.add(new Institution("Kızılay", "Afet bölgelerine yardım, kan bağışı ve sosyal hizmetler sağlar."));
        institutions.add(new Institution("Mehmetçik Vakfı", "Şehit ve gazi yakınlarına maddi ve manevi destek sağlar."));
        institutions.add(new Institution("LÖSEV", "Lösemili çocukların sağlık ve eğitim ihtiyaçlarını karşılar."));
        institutions.add(new Institution("TEGV", "Çocukların eğitimine destek vererek geleceğe hazırlar."));
        institutions.add(new Institution("Yeşilay", "Bağımlılıkla mücadele eder ve sağlıklı yaşamı teşvik eder."));
        saveData(institutions, INSTITUTIONS_FILE);
    }
}
// Dosya: src/main/java/com/donation/util/IDataService.java
package com.donation.util;

import com.donation.model.User;
import com.donation.model.Donation;
import java.util.List;

// INTERFACE KULLANIMI
public interface IDataService {
    void addUser(User user);
    void addDonation(Donation donation);
    List<User> getUsers();
    List<Donation> getDonations();
}
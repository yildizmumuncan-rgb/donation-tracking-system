package com.donation.controller;

import com.donation.app.Main;
import javafx.fxml.FXML;

import java.io.IOException;

public class StaffMainController {

    @FXML
    private void handleLogout() throws IOException {
        Main.setRoot("WelcomeView");
    }
}
package com.donation.controller;

import com.donation.app.Main;
import javafx.fxml.FXML;
import java.io.IOException;

public class WelcomeController {

    @FXML
    private void handleRegister() throws IOException {
        Main.setRoot("RegisterView");
    }

    @FXML
    private void handleUserLogin() throws IOException {
        Main.setRoot("UserLoginView");
    }

    @FXML
    private void handleStaffLogin() throws IOException {
        Main.setRoot("StaffLoginView");
    }
}
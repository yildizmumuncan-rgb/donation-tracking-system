package com.donation.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("WelcomeView"), 900, 600);

        // --- CSS EKLEME SATIRI ---
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        // -------------------------

        stage.setScene(scene);
        stage.setTitle("Bağış Takip Sistemi");
        stage.setResizable(false);
        stage.show();
    }

    // Sahneler arası geçiş için static metot
    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/view/" + fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}
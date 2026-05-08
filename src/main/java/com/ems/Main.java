package com.ems;

import com.ems.service.DataService;
import com.ems.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Main entry point for the Employee Management System application.
 * Initializes data, loads the UI, and handles application lifecycle.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialize data service and load data
        DataService dataService = DataService.getInstance();
        dataService.loadData();
        dataService.loadSampleData(); // Load sample data if no persisted data

        // Load CSS
        String css = getClass().getResource("/styles/main.css").toExternalForm();

        // Create the login view
        com.ems.view.LoginView loginView = new com.ems.view.LoginView();
        Scene loginScene = new Scene(loginView.getRoot(), 1280, 800);
        loginScene.getStylesheets().add(css);

        primaryStage.setTitle("EMS - Admin Login");
        primaryStage.setScene(loginScene);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(700);
        primaryStage.show();

        // Handle login success
        loginView.setOnLoginSuccess(() -> {
            // Create the main view
            MainView mainView = new MainView();
            Scene mainScene = new Scene(mainView.getRoot(), 1280, 800);
            mainScene.getStylesheets().add(css);

            primaryStage.setTitle("Employee Management System");
            primaryStage.setScene(mainScene);
            System.out.println("Login successful. Accessing dashboard...");
        });

        // Save data on application close
        primaryStage.setOnCloseRequest(event -> {
            dataService.saveData();
            System.out.println("Data saved successfully. Goodbye!");
        });
    }

    /**
     * Main method — launches the JavaFX application.
     */
    public static void main(String[] args) {
        launch(args);
    }
}

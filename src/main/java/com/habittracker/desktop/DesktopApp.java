package com.habittracker.desktop;

import com.habittracker.HabitTrackerApplication;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

public class DesktopApp extends Application {

    private static ConfigurableApplicationContext springContext;
    private static final String APP_URL = "http://localhost:8080";
    private static final int WIDTH = 1200;
    private static final int HEIGHT = 800;

    public static void main(String[] args) {
        new Thread(() -> {
            springContext = SpringApplication.run(HabitTrackerApplication.class, args);
        }, "spring-boot").start();

        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Habit Tracker RPG");

        WebView webView = new WebView();
        WebEngine webEngine = webView.getEngine();
        webView.setStyle("-fx-background-color: #1A1A2E;");

        new Thread(() -> {
            try {
                for (int i = 0; i < 60; i++) {
                    try {
                        new java.net.URL(APP_URL).openConnection().connect();
                        break;
                    } catch (Exception e) {
                        Thread.sleep(1000);
                    }
                }
                Platform.runLater(() -> webEngine.load(APP_URL));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        StackPane root = new StackPane(webView);
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);

        primaryStage.setOnCloseRequest(event -> {
            Platform.exit();
            if (springContext != null) springContext.close();
            System.exit(0);
        });

        primaryStage.show();
    }
}

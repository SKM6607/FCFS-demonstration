package org.example.schedulingconcepts;

import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.schedulingconcepts.DialogsAndOthers.Controls;
import org.example.schedulingconcepts.DialogsAndOthers.HomePage;
import org.example.schedulingconcepts.DialogsAndOthers.QueueFIFO;
import org.example.schedulingconcepts.Interfaces.DefaultWindowsInterface;

/**
 * Enhanced MainWindow with home page navigation
 */
public class MainWindow extends Application implements DefaultWindowsInterface {

    private Stage primaryStage;
    private Scene homeScene;
    private Scene demoScene;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Create home page
        HomePage homePage = new HomePage(stage, this::showDemoPage);
        homePage.setStyle("""
    -fx-background-color: black;
    -fx-text-fill: white;
""");

        homeScene = new Scene(homePage, width - 100, height - 100);

        // Set initial scene to home page
        primaryStage.setTitle("FIFO Queue Scheduling Simulator");
        primaryStage.setScene(homeScene);
        primaryStage.show();
    }

    /**
     * Transitions to the demo/simulation page
     */
    private void showDemoPage() {
        // Create demo page components
        QueueFIFO queueFIFO = new QueueFIFO();
        Label label = new Label("SHOP AND CUSTOMERS");
        label.setFont(new Font("Arial", 24));
        label.setStyle("-fx-text-fill: #2b5797; -fx-font-weight: bold;");

        Controls controls = new Controls(queueFIFO);

        // Layout
        HBox bottomCentral = new HBox(controls);
        bottomCentral.setPrefSize(300, 150);
        bottomCentral.setMaxWidth(Region.USE_PREF_SIZE);
        bottomCentral.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane root = new StackPane(queueFIFO, bottomCentral, label);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);");
        StackPane.setMargin(bottomCentral, new Insets(10));
        StackPane.setAlignment(bottomCentral, Pos.TOP_LEFT);
        StackPane.setAlignment(label, Pos.TOP_CENTER);
        StackPane.setMargin(label, new Insets(20, 0, 0, 0));

        demoScene = new Scene(root, width - 100, height - 100);

        // Animate transition
        root.setOpacity(0);
        primaryStage.setScene(demoScene);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.5), root);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    public static void main() {
        launch();
    }
}
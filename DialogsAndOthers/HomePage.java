package org.example.schedulingconcepts.DialogsAndOthers;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.schedulingconcepts.Interfaces.DefaultWindowsInterface;

/**
 * Professional home page with animations for the Queue Scheduling Simulator
 */
public class HomePage extends StackPane implements DefaultWindowsInterface {

    private final Stage stage;
    private final Runnable onStartDemo;

    public HomePage(Stage stage, Runnable onStartDemo) {
        this.stage = stage;
        this.onStartDemo = onStartDemo;

        setupUI();
        startAnimations();
    }

    private void setupUI() {
        // Background with gradient
        setStyle("-fx-background-color: linear-gradient(135deg, #667eea 0%, #764ba2 100%);");

        // Main content container
        VBox mainContent = new VBox(30);
        mainContent.setAlignment(Pos.CENTER);
        mainContent.setPadding(new Insets(50));
        mainContent.setMaxWidth(800);

        // Animated header icon/logo area
        HBox iconArea = createAnimatedIconArea();

        // Title
        Label titleLabel = new Label("FIFO Queue Scheduling");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setEffect(createGlowEffect());

        // Subtitle
        Label subtitleLabel = new Label("Interactive Simulation & Analytics");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
        subtitleLabel.setTextFill(Color.rgb(255, 255, 255, 0.9));

        // Description cards
        HBox featuresBox = createFeaturesBox();

        // Start button
        Button startButton = createStartButton();

        // Info text
        Label infoLabel = new Label("Experience real-time queue management with beautiful visualizations");
        infoLabel.setFont(Font.font("Arial", 14));
        infoLabel.setTextFill(Color.rgb(255, 255, 255, 0.7));
        infoLabel.setWrapText(true);
        infoLabel.setMaxWidth(600);
        infoLabel.setAlignment(Pos.CENTER);

        mainContent.getChildren().addAll(
                iconArea,
                titleLabel,
                subtitleLabel,
                featuresBox,
                startButton,
                infoLabel
        );

        getChildren().add(mainContent);

        // Add floating particles in background
        addFloatingParticles();
    }

    private HBox createAnimatedIconArea() {
        HBox iconBox = new HBox(15);
        iconBox.setAlignment(Pos.CENTER);

        // Create animated circles representing people in queue
        for (int i = 0; i < 5; i++) {
            Circle person = new Circle(20);
            person.setFill(Color.rgb(255, 255, 255, 0.3));
            person.setStroke(Color.WHITE);
            person.setStrokeWidth(2);

            // Animate each circle with delay
            animateCircle(person, i * 0.2);
            iconBox.getChildren().add(person);
        }

        return iconBox;
    }

    private void animateCircle(Circle circle, double delay) {
        // Bounce animation
        TranslateTransition bounce = new TranslateTransition(Duration.seconds(1), circle);
        bounce.setFromY(0);
        bounce.setToY(-15);
        bounce.setCycleCount(Timeline.INDEFINITE);
        bounce.setAutoReverse(true);
        bounce.setInterpolator(Interpolator.EASE_BOTH);
        bounce.setDelay(Duration.seconds(delay));

        // Pulse animation
        ScaleTransition pulse = new ScaleTransition(Duration.seconds(1), circle);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.2);
        pulse.setToY(1.2);
        pulse.setCycleCount(Timeline.INDEFINITE);
        pulse.setAutoReverse(true);
        pulse.setDelay(Duration.seconds(delay));

        bounce.play();
        pulse.play();
    }

    private HBox createFeaturesBox() {
        HBox featuresBox = new HBox(20);
        featuresBox.setAlignment(Pos.CENTER);
        featuresBox.setPadding(new Insets(20, 0, 20, 0));

        // Feature cards
        VBox feature1 = createFeatureCard(
                "📊",
                "Visual Analytics",
                "Real-time queue statistics"
        );

        VBox feature2 = createFeatureCard(
                "⚡",
                "Live Simulation",
                "Watch FIFO in action"
        );

        VBox feature3 = createFeatureCard(
                "📈",
                "Gantt Charts",
                "Timeline visualization"
        );

        featuresBox.getChildren().addAll(feature1, feature2, feature3);
        return featuresBox;
    }

    private VBox createFeatureCard(String emoji, String title, String description) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setPrefSize(200, 150);
        card.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-border-color: rgba(255, 255, 255, 0.3);" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 15px;" +
                        "-fx-background-radius: 15px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 5);"
        );

        Label emojiLabel = new Label(emoji);
        emojiLabel.setFont(Font.font(40));

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.WHITE);

        Label descLabel = new Label(description);
        descLabel.setFont(Font.font("Arial", 12));
        descLabel.setTextFill(Color.rgb(255, 255, 255, 0.8));
        descLabel.setWrapText(true);
        descLabel.setAlignment(Pos.CENTER);

        card.getChildren().addAll(emojiLabel, titleLabel, descLabel);

        // Hover effect
        card.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });

        card.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });

        return card;
    }

    private Button createStartButton() {
        Button startButton = new Button("🚀  START DEMO");
        startButton.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        startButton.setPrefSize(250, 60);
        startButton.setCursor(Cursor.HAND);

        startButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #f093fb 0%, #f5576c 100%);" +
                        "-fx-text-fill: white;" +
                        "-fx-border-radius: 30px;" +
                        "-fx-background-radius: 30px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 15, 0, 0, 5);"
        );

        // Hover animation
        startButton.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), startButton);
            st.setToX(1.1);
            st.setToY(1.1);
            st.play();

            startButton.setStyle(
                    "-fx-background-color: linear-gradient(to right, #f5576c 0%, #f093fb 100%);" +
                            "-fx-text-fill: white;" +
                            "-fx-border-radius: 30px;" +
                            "-fx-background-radius: 30px;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 20, 0, 0, 8);"
            );
        });

        startButton.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), startButton);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();

            startButton.setStyle(
                    "-fx-background-color: linear-gradient(to right, #f093fb 0%, #f5576c 100%);" +
                            "-fx-text-fill: white;" +
                            "-fx-border-radius: 30px;" +
                            "-fx-background-radius: 30px;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 15, 0, 0, 5);"
            );
        });

        // Click animation and action
        startButton.setOnAction(e -> {
            animateTransition();
        });

        // Pulse animation for the button
        Timeline pulse = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(startButton.scaleXProperty(), 1.0)),
                new KeyFrame(Duration.seconds(0.5), new KeyValue(startButton.scaleXProperty(), 1.05)),
                new KeyFrame(Duration.seconds(1), new KeyValue(startButton.scaleXProperty(), 1.0))
        );
        pulse.setCycleCount(Timeline.INDEFINITE);
        pulse.play();

        return startButton;
    }

    private void animateTransition() {
        // Fade out animation before starting demo
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.5), this);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        ScaleTransition scaleDown = new ScaleTransition(Duration.seconds(0.5), this);
        scaleDown.setFromX(1.0);
        scaleDown.setFromY(1.0);
        scaleDown.setToX(0.8);
        scaleDown.setToY(0.8);

        ParallelTransition parallel = new ParallelTransition(fadeOut, scaleDown);
        parallel.setOnFinished(e -> {
            if (onStartDemo != null) {
                onStartDemo.run();
            }
        });
        parallel.play();
    }

    private void addFloatingParticles() {
        for (int i = 0; i < 20; i++) {
            Circle particle = new Circle(3);
            particle.setFill(Color.rgb(255, 255, 255, 0.3));

            // Random position
            double x = Math.random() * width;
            double y = Math.random() * height;
            particle.setLayoutX(x);
            particle.setLayoutY(y);

            getChildren().add(0, particle); // Add behind main content

            // Floating animation
            TranslateTransition float1 = new TranslateTransition(
                    Duration.seconds(5 + Math.random() * 5), particle
            );
            float1.setFromY(0);
            float1.setToY(-50 - Math.random() * 50);
            float1.setCycleCount(Timeline.INDEFINITE);
            float1.setAutoReverse(true);
            float1.setInterpolator(Interpolator.EASE_BOTH);

            TranslateTransition float2 = new TranslateTransition(
                    Duration.seconds(4 + Math.random() * 4), particle
            );
            float2.setFromX(0);
            float2.setToX(-30 + Math.random() * 60);
            float2.setCycleCount(Timeline.INDEFINITE);
            float2.setAutoReverse(true);
            float2.setInterpolator(Interpolator.EASE_BOTH);

            float1.play();
            float2.play();
        }
    }

    private void startAnimations() {
        // Initial fade in
        setOpacity(0);
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1), this);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    private DropShadow createGlowEffect() {
        DropShadow glow = new DropShadow();
        glow.setColor(Color.rgb(255, 255, 255, 0.8));
        glow.setRadius(20);
        glow.setSpread(0.5);
        return glow;
    }
}
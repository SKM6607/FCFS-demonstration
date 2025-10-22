package org.example.schedulingconcepts.DialogsAndOthers;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * Enhanced Controls class with improved animations and visual feedback.
 * This class represents the control panel for the scheduling simulation.
 */
public class Controls extends VBox {

    // Animation constants
    private static final double BUTTON_SCALE_HOVER = 1.05;
    private static final double BUTTON_SCALE_PRESSED = 0.95;
    private static final Duration BUTTON_ANIMATION_DURATION = Duration.millis(150);
    private static final Duration COOLDOWN_DURATION = Duration.seconds(2);

    // Buttons for user interaction
    private final Button addButton = new Button("ADD");
    private final Button startButton = new Button("START");
    private final Button generateGanttChart = new Button("GENERATE ANALYTICS");

    // Reference to the FIFO queue being controlled
    private final QueueFIFO queueFIFO;

    /**
     * Constructor for the Controls class.
     *
     * @param queueFIFO The QueueFIFO instance to interact with.
     */
    public Controls(QueueFIFO queueFIFO) {
        this.queueFIFO = queueFIFO;

        // Set cursor to hand for interactive elements
        addButton.setCursor(Cursor.HAND);
        startButton.setCursor(Cursor.HAND);
        generateGanttChart.setCursor(Cursor.HAND);

        // Initially disable the generate analytics button
        generateGanttChart.setDisable(true);

        // VBox layout settings
        setSpacing(15);
        setPadding(new Insets(20));
        setAlignment(Pos.CENTER);

        // Set up button actions
        btnSetup();

        // Enhanced styling for the control panel with gradient and shadow
        setStyle("-fx-background-color: linear-gradient(to bottom, #4A90E2, #357ABD);" +
                "-fx-border-color: #2B5D9E;" +
                "-fx-border-width: 2px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 3);");

        // Create HBoxes for button rows
        HBox row1 = new HBox(addButton);
        row1.setAlignment(Pos.CENTER);

        HBox row2 = new HBox(startButton);
        row2.setAlignment(Pos.CENTER);

        HBox row3 = new HBox(generateGanttChart);
        row3.setAlignment(Pos.CENTER);

        // Set preferred sizes
        row1.setPrefSize(250, 130);
        row2.setPrefSize(250, 130);
        row1.setMaxWidth(USE_PREF_SIZE);
        row2.setMaxWidth(USE_PREF_SIZE);
        row3.setMaxWidth(250);

        // Add rows to VBox
        getChildren().addAll(row1, row2, row3);
        setPrefSize(300, 130);
        setMaxWidth(USE_PREF_SIZE);

        // Apply enhanced styling to buttons
        styleButton(addButton);
        styleButton(startButton);
        styleButton(generateGanttChart);

        // Add enhanced hover and press effects
        addEnhancedButtonEffects(addButton);
        addEnhancedButtonEffects(startButton);
        addEnhancedButtonEffects(generateGanttChart);
    }

    /**
     * Applies enhanced styling to a button with shadow effects.
     */
    private void styleButton(Button button) {
        String buttonStyle = "-fx-background-color: #FFFFFF;" +
                "-fx-text-fill: #357ABD;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 14px;" +
                "-fx-padding: 10 25 10 25;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);";
        button.setStyle(buttonStyle);
    }

    /**
     * Adds enhanced hover, press, and release animations to buttons.
     */
    private void addEnhancedButtonEffects(Button button) {
        // Create drop shadow effect for hover
        DropShadow hoverShadow = new DropShadow();
        hoverShadow.setColor(Color.rgb(53, 122, 189, 0.5));
        hoverShadow.setRadius(15);
        hoverShadow.setSpread(0.3);

        // Scale and shadow on hover
        button.setOnMouseEntered(e -> {
            if (!button.isDisabled()) {
                animateButtonScale(button, BUTTON_SCALE_HOVER);
                button.setEffect(hoverShadow);
                button.setStyle(button.getStyle() + "-fx-background-color: #E8F4FF;");
            }
        });

        // Restore on exit
        button.setOnMouseExited(e -> {
            if (!button.isDisabled()) {
                animateButtonScale(button, 1.0);
                button.setEffect(null);
                styleButton(button);
            }
        });

        // Press effect
        button.setOnMousePressed(e -> {
            if (!button.isDisabled()) {
                animateButtonScale(button, BUTTON_SCALE_PRESSED);
            }
        });

        // Release effect
        button.setOnMouseReleased(e -> {
            if (!button.isDisabled() && button.isHover()) {
                animateButtonScale(button, BUTTON_SCALE_HOVER);
            } else if (!button.isDisabled()) {
                animateButtonScale(button, 1.0);
            }
        });
    }

    /**
     * Animates the scale of a button smoothly.
     */
    private void animateButtonScale(Button button, double targetScale) {
        ScaleTransition scaleTransition = new ScaleTransition(BUTTON_ANIMATION_DURATION, button);
        scaleTransition.setToX(targetScale);
        scaleTransition.setToY(targetScale);
        scaleTransition.setInterpolator(Interpolator.EASE_BOTH);
        scaleTransition.play();
    }

    /**
     * Creates a loading animation effect on a button.
     */
    private void createLoadingEffect(Button button) {
        RotateTransition rotate = new RotateTransition(Duration.seconds(1), button);
        rotate.setByAngle(360);
        rotate.setCycleCount(Timeline.INDEFINITE);
        rotate.setInterpolator(Interpolator.LINEAR);
        rotate.play();

        // Store the animation so we can stop it later
        button.setUserData(rotate);
    }

    /**
     * Stops the loading animation effect.
     */
    private void stopLoadingEffect(Button button) {
        Object userData = button.getUserData();
        if (userData instanceof RotateTransition) {
            ((RotateTransition) userData).stop();
            button.setRotate(0); // Reset rotation
            button.setUserData(null);
        }
    }

    /**
     * Sets up the event handlers for the buttons with enhanced feedback.
     */
    private void btnSetup() {
        Alert alert = new Alert(Alert.AlertType.ERROR, "Error: Maximum members have reached!");

        // Event handler for the ADD button
        addButton.setOnAction(_ -> {
            try {
                // Disable buttons and show loading state
                addButton.setDisable(true);
                startButton.setDisable(true);

                // Add success feedback animation
                queueFIFO.addMember();

                // Add a brief flash effect to indicate success
                FadeTransition flash = new FadeTransition(Duration.millis(100), addButton);
                flash.setFromValue(1.0);
                flash.setToValue(0.6);
                flash.setCycleCount(2);
                flash.setAutoReverse(true);
                flash.play();

                // Cooldown period
                PauseTransition cooldown = new PauseTransition(COOLDOWN_DURATION);
                cooldown.setOnFinished(ev -> {
                    addButton.setDisable(false);
                    startButton.setDisable(false);
                });
                cooldown.play();

            } catch (InterruptedException e) {
                alert.setTitle("Error!");
                alert.show();
                addButton.setDisable(false);
                startButton.setDisable(false);
            }
        });

        // Event handler for the START button
        startButton.setOnAction(_ -> {
            startButton.setDisable(true);

            // Add visual feedback that processing has started
            Timeline pulseTimeline = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(startButton.opacityProperty(), 1.0)),
                    new KeyFrame(Duration.millis(500), new KeyValue(startButton.opacityProperty(), 0.6)),
                    new KeyFrame(Duration.seconds(1), new KeyValue(startButton.opacityProperty(), 1.0))
            );
            pulseTimeline.setCycleCount(Timeline.INDEFINITE);
            pulseTimeline.play();

            queueFIFO.serveEntireQueue(() -> {
                pulseTimeline.stop();
                startButton.setOpacity(1.0);
                startButton.setDisable(false);
                generateGanttChart.setDisable(false);

                // Animate the analytics button to draw attention
                ScaleTransition attention = new ScaleTransition(Duration.millis(300), generateGanttChart);
                attention.setFromX(1.0);
                attention.setFromY(1.0);
                attention.setToX(1.1);
                attention.setToY(1.1);
                attention.setCycleCount(4);
                attention.setAutoReverse(true);
                attention.play();
            });
        });

        // Event handler for the GENERATE ANALYTICS button
        generateGanttChart.setOnAction(_ -> {
            // Create a fade-out effect before showing dialog
            FadeTransition fadeOut = new FadeTransition(Duration.millis(200), generateGanttChart);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.5);
            fadeOut.setOnFinished(e -> {
                QueueStatsDialog dialog = new QueueStatsDialog(queueFIFO.getTimes());
                dialog.show();
                generateGanttChart.setDisable(true);

                // Fade back in (even though disabled)
                FadeTransition fadeIn = new FadeTransition(Duration.millis(200), generateGanttChart);
                fadeIn.setFromValue(0.5);
                fadeIn.setToValue(1.0);
                fadeIn.play();
            });
            fadeOut.play();
        });
    }
}
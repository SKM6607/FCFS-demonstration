package org.example.schedulingconcepts.DialogsAndOthers;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;

/**
 * Beautiful Gantt Chart visualization for queue scheduling
 */
public class GanttChartDialog {

    private final ArrayList<float[]> timeData; // {arrival, burst, waiting, completion, TAT}
    private static final int ROW_HEIGHT = 50;
    private static final int TIME_SCALE = 10; // pixels per time unit
    private static final int LEFT_MARGIN = 100;
    private static final int TOP_MARGIN = 60;

    // Colors for different states
    private static final Color ARRIVAL_COLOR = Color.rgb(255, 183, 77, 0.8);  // Orange
    private static final Color WAITING_COLOR = Color.rgb(255, 112, 67, 0.8);  // Red-Orange
    private static final Color EXECUTING_COLOR = Color.rgb(92, 184, 92, 0.8); // Green
    private static final Color GRID_COLOR = Color.rgb(200, 200, 200, 0.3);
    private static final Color TEXT_COLOR = Color.rgb(50, 50, 50);

    public GanttChartDialog(ArrayList<float[]> timeData) {
        this.timeData = timeData;
    }

    public void show() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Gantt Chart - FIFO Schedule Visualization");

        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f9fa, #ffffff);");

        // Title
        Label titleLabel = new Label("📊 Gantt Chart - Timeline Visualization");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.rgb(43, 87, 151));

        // Legend
        HBox legend = createLegend();

        // Calculate canvas dimensions
        float maxTime = 0;
        for (float[] data : timeData) {
            maxTime = Math.max(maxTime, data[3]); // completion time
        }

        int canvasWidth = LEFT_MARGIN + (int)(maxTime * TIME_SCALE) + 100;
        int canvasHeight = TOP_MARGIN + (timeData.size() * ROW_HEIGHT) + 50;

        // Create canvas
        Canvas canvas = new Canvas(canvasWidth, canvasHeight);
        drawGanttChart(canvas);

        // Scroll pane for large charts
        ScrollPane scrollPane = new ScrollPane(canvas);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setPrefViewportWidth(Math.min(1200, canvasWidth));
        scrollPane.setPrefViewportHeight(Math.min(600, canvasHeight));
        scrollPane.setStyle("-fx-background: white; -fx-border-color: #dee2e6; -fx-border-width: 1px;");

        root.getChildren().addAll(titleLabel, legend, scrollPane);

        Scene scene = new Scene(root);
        dialog.setScene(scene);

        // Fade in animation
        root.setOpacity(0);
        canvas.setScaleX(0.9);
        canvas.setScaleY(0.9);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), root);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(500), canvas);
        scaleUp.setFromX(0.9);
        scaleUp.setFromY(0.9);
        scaleUp.setToX(1.0);
        scaleUp.setToY(1.0);

        ParallelTransition parallel = new ParallelTransition(fadeIn, scaleUp);

        dialog.show();
        parallel.play();
    }

    private HBox createLegend() {
        HBox legend = new HBox(30);
        legend.setAlignment(Pos.CENTER);
        legend.setPadding(new Insets(10));
        legend.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #dee2e6;" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 5px;" +
                        "-fx-background-radius: 5px;"
        );

        legend.getChildren().addAll(
                createLegendItem("⏰ Arrival", ARRIVAL_COLOR),
                createLegendItem("⏳ Waiting", WAITING_COLOR),
                createLegendItem("⚡ Executing", EXECUTING_COLOR)
        );

        return legend;
    }

    private HBox createLegendItem(String label, Color color) {
        HBox item = new HBox(8);
        item.setAlignment(Pos.CENTER_LEFT);

        // Color box
        VBox colorBox = new VBox();
        colorBox.setPrefSize(25, 15);
        colorBox.setStyle(
                "-fx-background-color: " + toRGBCode(color) + ";" +
                        "-fx-border-color: " + toRGBCode(color.darker()) + ";" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 3px;" +
                        "-fx-background-radius: 3px;"
        );

        Label textLabel = new Label(label);
        textLabel.setFont(Font.font("Arial", 12));
        textLabel.setTextFill(TEXT_COLOR);

        item.getChildren().addAll(colorBox, textLabel);
        return item;
    }

    private void drawGanttChart(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Clear and set background
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Calculate max time for grid
        float maxTime = 0;
        for (float[] data : timeData) {
            maxTime = Math.max(maxTime, data[3]);
        }

        // Draw grid
        drawGrid(gc, maxTime);

        // Draw timeline axis
        drawTimeAxis(gc, maxTime);

        // Draw each process
        for (int i = 0; i < timeData.size(); i++) {
            float[] data = timeData.get(i);
            float arrivalTime = data[0];
            float burstTime = data[1];
            float waitingTime = data[2];
            float completionTime = data[3];

            int y = TOP_MARGIN + (i * ROW_HEIGHT);

            // Draw process label
            gc.setFill(TEXT_COLOR);
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            gc.fillText("P" + (i + 1), 20, y + 25);

            // Draw arrival marker
            double arrivalX = LEFT_MARGIN + (arrivalTime * TIME_SCALE);
            gc.setFill(ARRIVAL_COLOR);
            gc.fillOval(arrivalX - 5, y + 15, 10, 10);

            // Calculate execution start time
            float executionStart = completionTime - burstTime;

            // Draw waiting period (from arrival to execution start)
            if (waitingTime > 0) {
                double waitX = LEFT_MARGIN + (arrivalTime * TIME_SCALE);
                double waitWidth = waitingTime * TIME_SCALE;

                gc.setFill(WAITING_COLOR);
                gc.fillRoundRect(waitX, y + 5, waitWidth, 30, 5, 5);

                // Border
                gc.setStroke(WAITING_COLOR.darker());
                gc.setLineWidth(2);
                gc.strokeRoundRect(waitX, y + 5, waitWidth, 30, 5, 5);

                // Label
                if (waitWidth > 30) {
                    gc.setFill(Color.WHITE);
                    gc.setFont(Font.font("Arial", FontWeight.BOLD, 10));
                    gc.fillText("Wait", waitX + 5, y + 23);
                }
            }

            // Draw execution period
            double execX = LEFT_MARGIN + (executionStart * TIME_SCALE);
            double execWidth = burstTime * TIME_SCALE;

            gc.setFill(EXECUTING_COLOR);
            gc.fillRoundRect(execX, y + 5, execWidth, 30, 5, 5);

            // Border
            gc.setStroke(EXECUTING_COLOR.darker());
            gc.setLineWidth(2);
            gc.strokeRoundRect(execX, y + 5, execWidth, 30, 5, 5);

            // Label with time
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 10));
            String execLabel = String.format("BT: %.0f", burstTime);
            gc.fillText(execLabel, execX + 5, y + 23);

            // Draw completion marker
            double completionX = LEFT_MARGIN + (completionTime * TIME_SCALE);
            gc.setFill(Color.rgb(76, 175, 80));
            gc.fillPolygon(
                    new double[]{completionX - 5, completionX + 5, completionX},
                    new double[]{y + 38, y + 38, y + 43},
                    3
            );

            // Time labels
            gc.setFill(TEXT_COLOR);
            gc.setFont(Font.font("Arial", 9));
            gc.fillText(String.format("%.0f", arrivalTime), arrivalX - 5, y + 50);
            gc.fillText(String.format("%.0f", completionTime), completionX - 5, y + 50);
        }

        // Draw title on canvas
        gc.setFill(TEXT_COLOR);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        gc.fillText("Process Timeline (Time Units →)", LEFT_MARGIN, 25);
    }

    private void drawGrid(GraphicsContext gc, float maxTime) {
        gc.setStroke(GRID_COLOR);
        gc.setLineWidth(1);

        // Vertical grid lines every 10 time units
        for (int t = 0; t <= maxTime; t += 10) {
            double x = LEFT_MARGIN + (t * TIME_SCALE);
            gc.strokeLine(x, TOP_MARGIN, x, TOP_MARGIN + (timeData.size() * ROW_HEIGHT));
        }

        // Horizontal grid lines for each process
        for (int i = 0; i <= timeData.size(); i++) {
            double y = TOP_MARGIN + (i * ROW_HEIGHT);
            gc.strokeLine(LEFT_MARGIN, y, LEFT_MARGIN + (maxTime * TIME_SCALE), y);
        }
    }

    private void drawTimeAxis(GraphicsContext gc, float maxTime) {
        gc.setStroke(Color.rgb(100, 100, 100));
        gc.setLineWidth(2);

        // Main axis line
        double axisY = TOP_MARGIN + (timeData.size() * ROW_HEIGHT) + 10;
        gc.strokeLine(LEFT_MARGIN, axisY, LEFT_MARGIN + (maxTime * TIME_SCALE), axisY);

        // Time markers
        gc.setFill(TEXT_COLOR);
        gc.setFont(Font.font("Arial", FontWeight.NORMAL, 10));

        for (int t = 0; t <= maxTime; t += 10) {
            double x = LEFT_MARGIN + (t * TIME_SCALE);
            gc.strokeLine(x, axisY - 5, x, axisY + 5);
            gc.fillText(String.valueOf(t), x - 5, axisY + 20);
        }
    }

    private String toRGBCode(Color color) {
        return String.format("rgba(%d, %d, %d, %.2f)",
                (int)(color.getRed() * 255),
                (int)(color.getGreen() * 255),
                (int)(color.getBlue() * 255),
                color.getOpacity());
    }
}
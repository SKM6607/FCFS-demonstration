package org.example.schedulingconcepts.DialogsAndOthers;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;

/**
 * Enhanced QueueStatsDialog with Gantt Chart integration
 */
public class QueueStatsDialog {

    private final ArrayList<float[]> timeData;

    public QueueStatsDialog(ArrayList<float[]> timeData) {
        this.timeData = timeData;
    }

    public void show() {
        Stage dialog = new Stage();
        dialog.setResizable(false);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("FCFS Queue Statistics");

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 0);");

        // Title Label
        Label titleLabel = new Label("📊 Queue Performance Analytics");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2b5797;" +
                "-fx-padding: 0 0 10 0;");

        // TableView setup with enhanced styling
        TableView<TimeRow> table = new TableView<>();
        table.setStyle("-fx-background-color: white;" +
                "-fx-border-color: #dee2e6;" +
                "-fx-border-width: 1px;" +
                "-fx-border-radius: 5px;");

        // Define columns
        TableColumn<TimeRow, Integer> idxCol = new TableColumn<>("Person #");
        idxCol.setCellValueFactory(new PropertyValueFactory<>("index"));
        idxCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<TimeRow, Float> atCol = new TableColumn<>("Arrival Time");
        atCol.setCellValueFactory(new PropertyValueFactory<>("arrivalTime"));
        atCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<TimeRow, Float> btCol = new TableColumn<>("Burst Time");
        btCol.setCellValueFactory(new PropertyValueFactory<>("burstTime"));
        btCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<TimeRow, Float> wtCol = new TableColumn<>("Waiting Time");
        wtCol.setCellValueFactory(new PropertyValueFactory<>("waitingTime"));
        wtCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<TimeRow, Float> ctCol = new TableColumn<>("Completion Time");
        ctCol.setCellValueFactory(new PropertyValueFactory<>("completionTime"));
        ctCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<TimeRow, Float> tatCol = new TableColumn<>("Turnaround Time");
        tatCol.setCellValueFactory(new PropertyValueFactory<>("turnAroundTime"));
        tatCol.setStyle("-fx-alignment: CENTER;");

        table.getColumns().addAll(idxCol, atCol, btCol, wtCol, ctCol, tatCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Populate table
        float totalWT = 0;
        float totalTAT = 0;

        for (int i = 0; i < timeData.size(); i++) {
            float[] row = timeData.get(i);
            totalWT += row[2];
            totalTAT += row[4];
            table.getItems().add(new TimeRow(
                    i + 1, row[0], row[1], row[2], row[3], row[4]
            ));
        }

        // Calculate averages
        float avgWT = totalWT / timeData.size();
        float avgTAT = totalTAT / timeData.size();

        // Enhanced summary section with cards
        VBox summaryBox = new VBox(10);
        summaryBox.setStyle("-fx-background-color: white;" +
                "-fx-border-color: #4A90E2;" +
                "-fx-border-width: 2px;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 15;" +
                "-fx-effect: dropshadow(gaussian, rgba(74,144,226,0.3), 8, 0, 0, 2);");

        Label summaryTitle = new Label("📈 Summary Statistics");
        summaryTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2b5797;");

        Label avgWTLabel = new Label(String.format("⏱️  Average Waiting Time: %.2f units", avgWT));
        avgWTLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #495057;");

        Label avgTATLabel = new Label(String.format("⏰  Average Turnaround Time: %.2f units", avgTAT));
        avgTATLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #495057;");

        Label totalProcessed = new Label(String.format("👥  Total Customers Served: %d", timeData.size()));
        totalProcessed.setStyle("-fx-font-size: 14px; -fx-text-fill: #495057;");

        summaryBox.getChildren().addAll(summaryTitle, avgWTLabel, avgTATLabel, totalProcessed);

        // Button to show Gantt Chart
        Button ganttButton = createGanttButton();
        ganttButton.setOnAction(e -> {
            GanttChartDialog ganttDialog = new GanttChartDialog(timeData);
            ganttDialog.show();
        });

        HBox buttonBox = new HBox(ganttButton);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        root.getChildren().addAll(titleLabel, table, summaryBox, buttonBox);

        Scene scene = new Scene(root, 800, 550);
        dialog.setScene(scene);

        // Add fade-in animation when dialog appears
        root.setOpacity(0);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(400), root);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        // Add scale animation for the summary box
        summaryBox.setScaleX(0.8);
        summaryBox.setScaleY(0.8);
        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(400), summaryBox);
        scaleUp.setFromX(0.8);
        scaleUp.setFromY(0.8);
        scaleUp.setToX(1.0);
        scaleUp.setToY(1.0);

        dialog.show();
        fadeIn.play();
        scaleUp.play();
    }

    private Button createGanttButton() {
        Button button = new Button("📊 VIEW GANTT CHART");
        button.setCursor(Cursor.HAND);
        button.setStyle(
                "-fx-background-color: linear-gradient(to right, #667eea 0%, #764ba2 100%);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 12 30 12 30;" +
                        "-fx-border-radius: 25px;" +
                        "-fx-background-radius: 25px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 3);"
        );

        // Hover effect
        button.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), button);
            st.setToX(1.08);
            st.setToY(1.08);
            st.play();
        });

        button.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), button);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });

        return button;
    }

    /**
     * Inner class representing a row in the statistics table.
     */
    public static class TimeRow {
        private final int index;
        private final float arrivalTime;
        private final float burstTime;
        private final float waitingTime;
        private final float completionTime;
        private final float turnAroundTime;

        public TimeRow(int index, float arrivalTime, float burstTime,
                       float waitingTime, float completionTime, float turnAroundTime) {
            this.index = index;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
            this.waitingTime = waitingTime;
            this.completionTime = completionTime;
            this.turnAroundTime = turnAroundTime;
        }

        public int getIndex() { return index; }
        public float getArrivalTime() { return arrivalTime; }
        public float getBurstTime() { return burstTime; }
        public float getWaitingTime() { return waitingTime; }
        public float getCompletionTime() { return completionTime; }
        public float getTurnAroundTime() { return turnAroundTime; }
    }
}
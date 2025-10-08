package org.example.schedulingconcepts.DialogsAndOthers;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;

public class QueueStatsDialog {

    private final ArrayList<float[]> timeData; // {arrival, burst, waiting, completion, TAT}

    public QueueStatsDialog(ArrayList<float[]> timeData) {
        this.timeData = timeData;
    }

    public void show() {
        Stage dialog = new Stage();
        dialog.setResizable(false);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("FCFS Queue Statistics");

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        // TableView setup
        TableView<TimeRow> table = new TableView<>();

        TableColumn<TimeRow, Integer> idxCol = new TableColumn<>("Person");
        idxCol.setCellValueFactory(new PropertyValueFactory<>("index"));

        TableColumn<TimeRow, Float> atCol = new TableColumn<>("Arrival Time");
        atCol.setCellValueFactory(new PropertyValueFactory<>("arrivalTime"));

        TableColumn<TimeRow, Float> btCol = new TableColumn<>("Burst Time");
        btCol.setCellValueFactory(new PropertyValueFactory<>("burstTime"));

        TableColumn<TimeRow, Float> wtCol = new TableColumn<>("Waiting Time");
        wtCol.setCellValueFactory(new PropertyValueFactory<>("waitingTime"));

        TableColumn<TimeRow, Float> ctCol = new TableColumn<>("Completion Time");
        ctCol.setCellValueFactory(new PropertyValueFactory<>("completionTime"));

        TableColumn<TimeRow, Float> tatCol = new TableColumn<>("Turnaround Time");
        tatCol.setCellValueFactory(new PropertyValueFactory<>("turnAroundTime"));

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

        // Summary label
        Label avgLabel = new Label(String.format(
                "Average Waiting Time: %.2f    |    Average Turnaround Time: %.2f",
                avgWT, avgTAT
        ));
        avgLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2b5797;");

        root.getChildren().addAll(table, avgLabel);

        Scene scene = new Scene(root, 700, 400);
        dialog.setScene(scene);
        dialog.show();
    }

    // Inner class for table data
    public static class TimeRow {
        private final int index;
        private final float arrivalTime;
        private final float burstTime;
        private final float waitingTime;
        private final float completionTime;
        private final float turnAroundTime;

        public TimeRow(int index, float arrivalTime, float burstTime, float waitingTime, float completionTime, float turnAroundTime) {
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

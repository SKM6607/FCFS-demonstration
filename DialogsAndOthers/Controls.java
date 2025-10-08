package org.example.schedulingconcepts.DialogsAndOthers;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class Controls extends VBox {

    private final Button addButton = new Button("ADD");
    private final Button startButton = new Button("START");
    private final Button generateGanttChart = new Button("GENERATE GANTT CHART");
    private final QueueFIFO queueFIFO;

    public Controls(QueueFIFO queueFIFO) {
        this.queueFIFO = queueFIFO;
        addButton.setCursor(Cursor.HAND);
        startButton.setCursor(Cursor.HAND);
        generateGanttChart.setCursor(Cursor.HAND);
        generateGanttChart.setDisable(true);
        // VBox layout
        setSpacing(15);
        setPadding(new Insets(20));
        setAlignment(Pos.CENTER);
        btnSetup();
        // Inline style for panel
        setStyle("-fx-background-color: linear-gradient(to bottom, #4A90E2, #357ABD);"
                + "-fx-border-color: #2B5D9E;"
                + "-fx-border-width: 2px;"
                + "-fx-border-radius: 10px;"
                + "-fx-background-radius: 10px;");

        // Row 1: ADD & REMOVE
        HBox row1 = new HBox(addButton);
        row1.setAlignment(Pos.CENTER);
        // Row 2: START
        HBox row2 = new HBox(startButton);
        row2.setAlignment(Pos.CENTER);
        // Row 3: Gantt Chart
        HBox row3 = new HBox(generateGanttChart);
        row3.setAlignment(Pos.CENTER);
        row1.setPrefSize(250,130);
        row2.setPrefSize(250,130);
        row1.setMaxWidth(USE_PREF_SIZE);
        row2.setMaxWidth(USE_PREF_SIZE);
        row3.setMaxWidth(250);
        getChildren().addAll(row1, row2, row3);
        setPrefSize(300,130);
        // Inline style for buttons
        String buttonStyle = "-fx-background-color: #FFFFFF;"
                + "-fx-text-fill: #357ABD;"
                + "-fx-font-weight: bold;"
                + "-fx-font-size: 14px;"
                + "-fx-padding: 8 20 8 20;"
                + "-fx-border-radius: 5px;"
                + "-fx-background-radius: 5px;" ;
        setMaxWidth(USE_PREF_SIZE);
        addButton.setStyle(buttonStyle);
        startButton.setStyle(buttonStyle);
        generateGanttChart.setStyle(buttonStyle);
        // Optional: hover effect
        addButton.setOnMouseEntered(e -> addButton.setStyle(buttonStyle + "-fx-background-color: #D0E4FF;"));
        addButton.setOnMouseExited(e -> addButton.setStyle(buttonStyle));

        startButton.setOnMouseEntered(e -> startButton.setStyle(buttonStyle + "-fx-background-color: #D0E4FF;"));
        startButton.setOnMouseExited(e -> startButton.setStyle(buttonStyle));

        generateGanttChart.setOnMouseEntered(e -> generateGanttChart.setStyle(buttonStyle + "-fx-background-color: #D0E4FF;"));
        generateGanttChart.setOnMouseExited(e -> generateGanttChart.setStyle(buttonStyle));
    }
    private void btnSetup(){
        Alert alert=new Alert(Alert.AlertType.ERROR,"Error: Maximum members have reached!");
        addButton.setOnAction(_->{
            try {
                addButton.setDisable(true);
                startButton.setDisable(true);
                queueFIFO.addMember();
                PauseTransition cooldown = new PauseTransition(Duration.seconds(2));
                cooldown.setOnFinished(ev -> {addButton.setDisable(false);startButton.setDisable(false);});
                cooldown.play();
            } catch (InterruptedException e) {
                alert.setTitle("Error!");
                alert.show();
            }
        });
        startButton.setOnAction(_->{
                startButton.setDisable(true);
                queueFIFO.serveEntireQueue(() -> {
                    startButton.setDisable(false);
                    generateGanttChart.setDisable(false);
                });
        });
        generateGanttChart.setOnAction(_->{
            QueueStatsDialog dialog = new QueueStatsDialog(queueFIFO.getTimes());
            dialog.show();
            generateGanttChart.setDisable(true);
        });
    }
}



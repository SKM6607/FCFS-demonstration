package org.example.schedulingconcepts;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.example.schedulingconcepts.DialogsAndOthers.Controls;
import org.example.schedulingconcepts.DialogsAndOthers.QueueFIFO;
import org.example.schedulingconcepts.Interfaces.DefaultWindowsInterface;

public class MainWindow extends Application implements DefaultWindowsInterface {
    @Override
    public void start(Stage stage) {
        QueueFIFO queueFIFO = new QueueFIFO(); // single instance
        Label label=new Label("SHOP AND CUSTOMERS");
        label.setFont(new Font("Arial",24));
        Controls controls = new Controls(queueFIFO);
        // Layout
        // Canvas in center
        HBox bottomCentral=new HBox(controls);
        bottomCentral.setPrefSize(300,150);
        bottomCentral.setMaxWidth(Region.USE_PREF_SIZE);
        bottomCentral.setMaxHeight(Region.USE_PREF_SIZE);
        StackPane root=new StackPane(queueFIFO,bottomCentral,label);
        StackPane.setMargin(bottomCentral,new Insets(10));
        StackPane.setAlignment(bottomCentral,Pos.TOP_LEFT);
        StackPane.setAlignment(label,Pos.TOP_CENTER);
        Scene scene = new Scene(root, width - 100, height - 100);
        stage.setTitle("Shop and Customers");
        stage.setScene(scene);
        stage.show();
    }

    public static void main() {
        launch();
    }
}
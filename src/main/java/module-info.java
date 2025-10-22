module org.example.schedulingconcepts {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires java.desktop;

    opens org.example.schedulingconcepts to javafx.fxml;
    exports org.example.schedulingconcepts;
    exports org.example.schedulingconcepts.Interfaces;
    opens org.example.schedulingconcepts.Interfaces to javafx.fxml;
    exports org.example.schedulingconcepts.DialogsAndOthers;
    opens org.example.schedulingconcepts.DialogsAndOthers to javafx.fxml;
}

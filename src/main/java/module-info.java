module org.example.gra {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires annotations;

    opens org.example.gra to javafx.fxml;
    exports org.example.gra;
}
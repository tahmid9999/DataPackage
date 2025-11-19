module com.example.datapackagepractice2 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;


    opens com.example.datapackagepractice2 to javafx.fxml;
    exports com.example.datapackagepractice2;
}
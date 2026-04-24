module com.example.week13_cp2 {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.week13_cp2 to javafx.fxml;
    exports com.example.week13_cp2;
}
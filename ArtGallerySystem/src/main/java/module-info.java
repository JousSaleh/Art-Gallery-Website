

module com.artgallery {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.artgallery.controller to javafx.fxml;
    exports com.artgallery;
}
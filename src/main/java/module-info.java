// Changed module name to match the simplified package structure
module final_project {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // Export the Gui package
    exports Gui to javafx.graphics, javafx.fxml;
    // Open the Gui package for FXML if needed
    opens Gui to javafx.fxml;

    // Open the Main_Code package
    opens Main to javafx.base, javafx.controls;
}

package Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class ManagementController {

    @FXML
    private Button addButton;

    @FXML
    private Button editButton;

    @FXML
    private Button deleteButton;

    @FXML
    private void initialize() {
        // This runs automatically when the Management view loads
        System.out.println("ManagementController initialized");
    }

    @FXML
    private void handleAdd() {
        showInfo("Add button clicked!");
        // TODO: open add dialog or load form
    }

    @FXML
    private void handleEdit() {
        showInfo("Edit button clicked!");
        // TODO: open edit form or selection window
    }

    @FXML
    private void handleDelete() {
        showInfo("Delete button clicked!");
        // TODO: confirm deletion
    }

    private void showInfo(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

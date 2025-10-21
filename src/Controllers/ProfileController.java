package Controllers;

import Models.User;
import Utils.NotificationUtil;
import Utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ProfileController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private Label roleLabel;

    private DashboardController dashboardController;

    /**
     * This method allows the DashboardController to pass a reference of itself
     * to this controller, establishing a communication channel.
     * @param dashboardController The main dashboard controller instance.
     */
    public void setDashboardController(DashboardController dashboardController) {
        this.dashboardController = dashboardController;
    }

    @FXML
    public void initialize() {
        loadUserData();
    }

    /**
     * Loads the currently logged-in user's data from the SessionManager
     * and populates the text fields in the profile view.
     */
    private void loadUserData() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            usernameField.setText(currentUser.getUsername());
            emailField.setText(currentUser.getEmail());
            roleLabel.setText(currentUser.getRole());
        }
    }

    /**
     * Handles the action of the "Save Changes" button. It updates the user's
     * information in the database and in the current session, then navigates
     * back to the main dashboard view.
     */
    @FXML
    private void handleSaveChanges() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) return;

        String newUsername = usernameField.getText();
        String newEmail = emailField.getText();

        // Basic validation
        if (newUsername.isEmpty() || newEmail.isEmpty()) {
            showNotification("Username and email cannot be empty.", false);
            return;
        }

        String sql = "UPDATE user SET username = ?, email = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newUsername);
            stmt.setString(2, newEmail);
            stmt.setInt(3, currentUser.getId());
            stmt.executeUpdate();

            // Also update the user object in the current session to reflect changes immediately
            currentUser.setUsername(newUsername);
            currentUser.setEmail(newEmail);

            showNotification("Profile updated successfully!", true);

            // Navigate back to the main dashboard view
            if (dashboardController != null) {
                dashboardController.showDashboardHome();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showNotification("Database Error: Could not update profile.", false);
        }
    }

    /**
     * Handles the action of the "Cancel" button. It navigates back to the
     * main dashboard view without saving any changes.
     */
    @FXML
    private void handleCancel() {
        if (dashboardController != null) {
            dashboardController.showDashboardHome();
        }
    }

    /**
     * A helper method to display a notification popup.
     * @param message The message to display.
     * @param success True for a green success message, false for a red error message.
     */
    private void showNotification(String message, boolean success) {
        if (usernameField.getScene() != null) {
            Stage stage = (Stage) usernameField.getScene().getWindow();
            NotificationUtil.showPopup(stage, message, success);
        }
    }
}


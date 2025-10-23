package Controllers;

import Models.User;
import Utils.NotificationUtil;
import Utils.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.net.URL; // <<< FIX 1: Added the import for the URL class.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField visiblePasswordField;
    @FXML private Label togglePassword;
    @FXML private Label messageLabel;

    private boolean passwordVisible = false;

    @FXML
    public void initialize() {
        // Set initial state for the password toggle icon
        togglePassword.setText("\u25CB"); // Represents an open eye

        // Bind the visible password field's text to the hidden one
        visiblePasswordField.textProperty().bindBidirectional(passwordField.textProperty());

        // Add a click event to toggle password visibility
        togglePassword.setOnMouseClicked(event -> {
            passwordVisible = !passwordVisible;

            if (passwordVisible) {
                visiblePasswordField.setVisible(true);
                visiblePasswordField.setManaged(true);
                passwordField.setVisible(false);
                passwordField.setManaged(false);
                togglePassword.setText("\u25CF"); // Represents a closed eye
            } else {
                visiblePasswordField.setVisible(false);
                visiblePasswordField.setManaged(false);
                passwordField.setVisible(true);
                passwordField.setManaged(true);
                togglePassword.setText("\u25CB"); // Represents an open eye
            }
        });
    }

    @FXML
    private void login(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showNotification("Username and password are required.", false);
            return;
        }

        // Fetch all user data to create a session
        String sql = "SELECT * FROM user WHERE username=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password");
                if (BCrypt.checkpw(password, storedHash)) {
                    // Create a User object with data from the database
                    User user = new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("email"),
                            storedHash, // password hash
                            rs.getString("role"),
                            rs.getString("image") // ✅ assign image here
                    );

                    // Use SessionManager to "log in" the user
                    SessionManager.login(user);

                    showNotification("Login successful! Welcome " + username, true);
                    loadDashboard(event);

                } else {
                    showNotification("Incorrect password.", false);
                }
            } else {
                showNotification("User not found.", false);
            }

        } catch (Exception e) {
            e.printStackTrace();
            showNotification("Database Error: " + e.getMessage(), false);
        }
    }

    /**
     * Loads the main dashboard view, replacing the login screen.
     * @param event The ActionEvent from the login button click.
     */
    private void loadDashboard(ActionEvent event) {
        try {
            URL dashboardUrl = getClass().getResource("/Resources/View/Dashboard.fxml");
            if (dashboardUrl == null) {
                showNotification("Error: Dashboard.fxml not found. Check path.", false);
                System.err.println("Failed to load FXML. The file '/Resources/View/Dashboard.fxml' was not found in the classpath.");
                return;
            }

            // <<< FIX 2: Changed to create an instance of FXMLLoader first.
            FXMLLoader loader = new FXMLLoader(dashboardUrl);
            Parent dashboardRoot = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(dashboardRoot);
            stage.setScene(scene);
            stage.setTitle("Dashboard");
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showNotification("Failed to load the dashboard view: " + e.getMessage(), false);
        }
    }

    @FXML
    private void handleSignupButton(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/Resources/View/Signup.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("Sign Up");
        stage.show();
    }

    private void showNotification(String message, boolean success) {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        NotificationUtil.showPopup(stage, message, success);
    }
}
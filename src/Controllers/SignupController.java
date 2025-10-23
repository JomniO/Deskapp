package Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import org.mindrot.jbcrypt.BCrypt;
import Utils.NotificationUtil;

public class SignupController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField visiblePasswordField;
    @FXML private Label togglePassword;
    @FXML private Label messageLabel;

    private boolean passwordVisible = false;

    @FXML
    public void initialize() {

        togglePassword.setText("\u25CF");

        visiblePasswordField.textProperty().bindBidirectional(passwordField.textProperty());

        togglePassword.setOnMouseClicked(event -> {
            passwordVisible = !passwordVisible;
            if (passwordVisible) {
                visiblePasswordField.setVisible(true);
                visiblePasswordField.setManaged(true);
                passwordField.setVisible(false);
                passwordField.setManaged(false);
                togglePassword.setText("\u25CF");
            } else {
                visiblePasswordField.setVisible(false);
                visiblePasswordField.setManaged(false);
                passwordField.setVisible(true);
                passwordField.setManaged(true);
                togglePassword.setText("\u25CB");
            }
        });
    }

    @FXML
    private void handleSignup(ActionEvent event) {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordVisible ? visiblePasswordField.getText().trim() : passwordField.getText().trim();

        if (!username.matches("[A-Za-z]+")) {
            showNotification("Username must contain only letters.", false);
            return;
        }

        if (!email.matches("^[A-Za-z0-9._%+-]+@(gmail|hotmail|outlook|yahoo)\\.com$")) {
            showNotification("Invalid email format.", false);
            return;
        }

        if (!password.matches("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&]).{6,}$")) {
            showNotification("Password must contain letters, numbers, and symbols.", false);
            return;
        }

        String hashed = BCrypt.hashpw(password, BCrypt.gensalt());

        String sql = "INSERT INTO user(username, email, password) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, email);
            stmt.setString(3, hashed);
            stmt.executeUpdate();

            showNotification("Signup successful!", true);

        } catch (Exception e) {
            e.printStackTrace();
            showNotification("Error: " + e.getMessage(), false);
        }
    }

    @FXML
    private void handleBackToLogin(ActionEvent event) throws IOException {
        loadLogin(event);
    }

    private void loadLogin(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/Resources/View/Login.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

        Scene scene = new Scene(root, 1024, 768);
        stage.setScene(scene);
        stage.setTitle("Login");
        stage.setMinWidth(1024);
        stage.setMinHeight(768);
        stage.centerOnScreen();
        stage.show();

    }

    private void showNotification(String message, boolean success) {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        NotificationUtil.showPopup(stage, message, success);
    }
}

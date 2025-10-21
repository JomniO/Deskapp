package Controllers;

import Models.User;
import Utils.SessionManager;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class DashboardController {

    @FXML private BorderPane mainPane;
    @FXML private VBox dashboardHomeView; // The welcome screen VBox from the FXML
    @FXML private Label usernameLabel;
    @FXML private Label initialsLabel;
    @FXML private HBox profileSection;
    @FXML private VBox profileDropdown;

    @FXML
    public void initialize() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            String username = currentUser.getUsername();
            usernameLabel.setText(username);
            if (username != null && !username.isEmpty()) {
                initialsLabel.setText(String.valueOf(username.charAt(0)).toUpperCase());
            }
        }
        // Set the initial view to the welcome screen
        mainPane.setCenter(dashboardHomeView);
        profileSection.setOnMouseClicked(this::toggleProfileDropdown);
    }

    private void toggleProfileDropdown(MouseEvent event) {
        boolean isVisible = profileDropdown.isVisible();
        if (isVisible) {
            hideDropdown();
        } else {
            showDropdown();
        }
    }

    /**
     * Public method that allows child controllers to switch the view back to the main dashboard screen.
     */
    public void showDashboardHome() {
        if (dashboardHomeView != null) {
            mainPane.setCenter(dashboardHomeView);
        }
    }

    @FXML
    private void handleProfile() {
        loadView("/Resources/View/Profile.fxml");
        hideDropdown();
    }

    @FXML
    private void handleSettings() {
        loadView("/Resources/View/Settings.fxml");
        hideDropdown();
    }

    @FXML
    private void handleLogout(MouseEvent event) {
        SessionManager.logout();
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Resources/View/Login.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads a view into the center of the main BorderPane and passes a reference of this
     * DashboardController to the new view's controller.
     */
    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();

            // This is the crucial step: get the controller of the loaded view
            Object controller = loader.getController();

            // Pass a reference of this controller to the child controller
            if (controller instanceof ProfileController) {
                ((ProfileController) controller).setDashboardController(this);
            } else if (controller instanceof SettingsController) {
                ((SettingsController) controller).setDashboardController(this);
            }

            mainPane.setCenter(view);
        } catch (IOException e) {
            System.err.println("Failed to load view: " + fxmlPath);
            e.printStackTrace();
        }
    }

    private void showDropdown() {
        profileDropdown.setVisible(true);
        profileDropdown.setManaged(true);
        FadeTransition ft = new FadeTransition(Duration.millis(200), profileDropdown);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    private void hideDropdown() {
        FadeTransition ft = new FadeTransition(Duration.millis(200), profileDropdown);
        ft.setFromValue(1);
        ft.setToValue(0);
        ft.setOnFinished(e -> {
            profileDropdown.setVisible(false);
            profileDropdown.setManaged(false);
        });
        ft.play();
    }
}


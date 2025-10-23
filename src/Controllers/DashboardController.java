package Controllers;

import Models.User;
import Utils.SessionManager;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.event.ActionEvent;

import java.io.File;
import java.io.IOException;

public class DashboardController {

    @FXML
    private BorderPane mainPane;
    @FXML
    private VBox dashboardHomeView;
    @FXML
    private Label usernameLabel;
    @FXML
    private HBox profileSection;
    @FXML
    private VBox profileDropdown;
    @FXML
    private ImageView dashboardProfileImage;

    @FXML
    public void initialize() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            usernameLabel.setText(currentUser.getUsername());
            loadProfileImage(currentUser.getImage());
        }

        // Clip the profile image as a circle
        Circle clip = new Circle(18, 18, 18);
        dashboardProfileImage.setClip(clip);

        mainPane.setCenter(dashboardHomeView);
        profileSection.setOnMouseClicked(this::toggleProfileDropdown);
    }

    private void toggleProfileDropdown(MouseEvent event) {
        boolean isVisible = profileDropdown.isVisible();
        if (isVisible) hideDropdown();
        else showDropdown();
    }

    public void showDashboardHome() {
        if (dashboardHomeView != null) mainPane.setCenter(dashboardHomeView);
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
    private void handleLogout(ActionEvent event) {
        SessionManager.logout();
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Resources/View/Login.fxml"));
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();

            Scene scene = new Scene(root, 1024, 768);
            stage.setScene(scene);
            stage.setTitle("Login");
            stage.setMinWidth(1024);
            stage.setMinHeight(768);

            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleManagement(ActionEvent event) {
        try {
            Parent managementView = FXMLLoader.load(getClass().getResource("/Resources/View/Management.fxml"));
            mainPane.setCenter(managementView);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            Object controller = loader.getController();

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

    public void loadProfileImage(String imagePath) {
        Image image;

        if (imagePath != null && !imagePath.isEmpty() && new File(imagePath).exists()) {
            image = new Image(new File(imagePath).toURI().toString());
        } else {
            image = new Image(getClass().getResourceAsStream("/Resources/Images/default_profile.png"));
        }

        dashboardProfileImage.setImage(image);
        dashboardProfileImage.setPreserveRatio(true);   // Important: preserve aspect ratio
        dashboardProfileImage.setSmooth(true);          // Smooth scaling

        // Fit the ImageView dimensions
        dashboardProfileImage.setFitWidth(36);
        dashboardProfileImage.setFitHeight(36);

        // Create a circular clip dynamically
        Circle clip = new Circle(dashboardProfileImage.getFitWidth() / 2, dashboardProfileImage.getFitHeight() / 2,
                Math.min(dashboardProfileImage.getFitWidth(), dashboardProfileImage.getFitHeight()) / 2);
        dashboardProfileImage.setClip(clip);
    }
}

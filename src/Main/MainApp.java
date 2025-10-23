package Main;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Load the initial FXML (Login page)
            Parent root = FXMLLoader.load(getClass().getResource("/Resources/View/Login.fxml"));
            Scene scene = new Scene(root, 1024, 768);

            primaryStage.setScene(scene);
            primaryStage.setTitle("Login");

            primaryStage.setMinWidth(1024);
            primaryStage.setMinHeight(768);

            primaryStage.centerOnScreen();

            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {
        launch(args);
    }
}

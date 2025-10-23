package Controllers;

import org.mindrot.jbcrypt.BCrypt;
import java.sql.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.VBox;

public class ManagementController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> sortByComboBox;
    @FXML private TableView<Item> tableView;
    @FXML private TableColumn<Item, String> idColumn;
    @FXML private TableColumn<Item, String> nameColumn;
    @FXML private TableColumn<Item, String> emailColumn;

    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private ObservableList<Item> itemList;
    private Connection conn;

    @FXML
    private void initialize() {
        connectDatabase();
        loadDataFromDatabase();

        // Table columns
        idColumn.setCellValueFactory(data -> data.getValue().idProperty());
        nameColumn.setCellValueFactory(data -> data.getValue().nameProperty());
        emailColumn.setCellValueFactory(data -> data.getValue().emailProperty());

        // Filtered & Sorted list for search
        FilteredList<Item> filteredData = new FilteredList<>(itemList, p -> true);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredData.setPredicate(item -> {
                if (newVal == null || newVal.isBlank()) return true;
                String lower = newVal.toLowerCase();
                return item.getId().toLowerCase().contains(lower)
                        || item.getName().toLowerCase().contains(lower)
                        || item.getEmail().toLowerCase().contains(lower);
            });
        });

        SortedList<Item> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tableView.comparatorProperty());
        tableView.setItems(sortedData);

        // Sort options
        sortByComboBox.setItems(FXCollections.observableArrayList("Id", "Name", "Email"));
        sortByComboBox.setValue("Id");
        sortByComboBox.setOnAction(e -> handleSort());
    }

    // Connect to MySQL database
    private void connectDatabase() {
        try {
            conn = DriverManager.getConnection(
                    "jdbc:mysql://127.0.0.1:3306/deskapp?useUnicode=true",
                    "root", "");
            System.out.println("Database connected!");
        } catch (SQLException e) {
            e.printStackTrace();
            showInfo("Database connection failed!");
        }
    }

    // Load data from database
    private void loadDataFromDatabase() {
        itemList = FXCollections.observableArrayList();
        try {
            String query = "SELECT id, username AS name, email FROM user"; // username mapped to name
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                itemList.add(new Item(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showInfo("Failed to load data from database!");
        }
    }

    // Sort handler
    private void handleSort() {
        String choice = sortByComboBox.getValue();
        switch (choice) {
            case "Id" -> tableView.getSortOrder().setAll(idColumn);
            case "Name" -> tableView.getSortOrder().setAll(nameColumn);
            case "Email" -> tableView.getSortOrder().setAll(emailColumn);
        }
    }

    // Add
    @FXML
    private void handleAdd(ActionEvent event) {
        TextField nameField = new TextField();
        TextField emailField = new TextField();

        nameField.setPromptText("Name");
        emailField.setPromptText("Email");

        VBox vbox = new VBox(10);
        vbox.getChildren().addAll(new Label("Name:"), nameField, new Label("Email:"), emailField);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add User");
        dialog.getDialogPane().setContent(vbox);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                if (!name.isEmpty() && !email.isEmpty()) {
                    try {
                        // Provide a dummy hashed password just to satisfy DB constraint
                        String dummyPassword = BCrypt.hashpw("changeme123", BCrypt.gensalt());

                        String sql = "INSERT INTO user (username, email, password) VALUES (?, ?, ?)";
                        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                        ps.setString(1, name);
                        ps.setString(2, email);
                        ps.setString(3, dummyPassword);
                        ps.executeUpdate();

                        ResultSet keys = ps.getGeneratedKeys();
                        if (keys.next()) {
                            int id = keys.getInt(1);
                            itemList.add(new Item(id, name, email));
                        }
                    } catch (SQLException e) {
                        e.printStackTrace();
                        showInfo("Failed to add user to database!");
                    }
                } else {
                    showInfo("Both fields are required!");
                }
            }
        });
    }

    // Edit
    @FXML
    private void handleEdit(ActionEvent event) {
        Item selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Select a user to edit.");
            return;
        }

        TextField nameField = new TextField(selected.getName());
        TextField emailField = new TextField(selected.getEmail());

        VBox vbox = new VBox(10);
        vbox.getChildren().addAll(new Label("Name:"), nameField, new Label("Email:"), emailField);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit User");
        dialog.getDialogPane().setContent(vbox);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                if (!name.isEmpty() && !email.isEmpty()) {
                    try {
                        String sql = "UPDATE user SET username=?, email=? WHERE id=?";
                        PreparedStatement ps = conn.prepareStatement(sql);
                        ps.setString(1, name);
                        ps.setString(2, email);
                        ps.setInt(3, Integer.parseInt(selected.getId()));
                        ps.executeUpdate();

                        selected.setName(name);
                        selected.setEmail(email);
                        tableView.refresh();
                    } catch (SQLException e) {
                        e.printStackTrace();
                        showInfo("Failed to update user in database!");
                    }
                } else {
                    showInfo("Both fields are required!");
                }
            }
        });
    }
    // Delete
    @FXML
    private void handleDelete(ActionEvent event) {
        Item selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Select a user to delete.");
            return;
        }
        try {
            String sql = "DELETE FROM user WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(selected.getId()));
            ps.executeUpdate();
            itemList.remove(selected);
        } catch (SQLException e) {
            e.printStackTrace();
            showInfo("Failed to delete user from database!");
        }
    }

    private void showInfo(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Item class
    public static class Item {
        private final javafx.beans.property.SimpleStringProperty id;
        private final javafx.beans.property.SimpleStringProperty name;
        private final javafx.beans.property.SimpleStringProperty email;

        public Item(int id, String name, String email) {
            this.id = new javafx.beans.property.SimpleStringProperty(String.valueOf(id));
            this.name = new javafx.beans.property.SimpleStringProperty(name);
            this.email = new javafx.beans.property.SimpleStringProperty(email);
        }

        public String getId() { return id.get(); }
        public String getName() { return name.get(); }
        public void setName(String value) { name.set(value); }
        public String getEmail() { return email.get(); }
        public void setEmail(String value) { email.set(value); }

        public javafx.beans.property.StringProperty idProperty() { return id; }
        public javafx.beans.property.StringProperty nameProperty() { return name; }
        public javafx.beans.property.StringProperty emailProperty() { return email; }
    }
}

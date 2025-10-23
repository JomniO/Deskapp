# Deskapp

Deskapp is a desktop application built with JavaFX that manages users and their information in a MySQL database. It provides full CRUD functionality for users (add, edit, delete), search, and sort options. Passwords are securely hashed using BCrypt.

---

## Features

**User Management (CRUD):**
- Add users (name & email)
- Edit users (name & email)
- Delete users
- Search users dynamically
- Sort users by ID, name, or email
- Integration with MySQL database
- Passwords are hashed using BCrypt (managed in the Settings page)
- Modern JavaFX UI with responsive TableView
- Simple dialogs for adding and editing users

---

## Screenshots

Replace the image links with actual screenshots from your app.

**Dashboard / Management Page**  
![Dashboard](Resources/Screenshots/dashboard.png)

**Add User Dialog**  
![Add User](Resources/Screenshots/add_user.png)

**Edit User Dialog**  
![Edit User](Resources/Screenshots/edit_user.png)

---

## Database

Setup MySQL Database:

Create a database named deskapp.

Create a table user:

CREATE TABLE user (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL
);


The password field is required for compatibility with the settings page, but CRUD operations in ManagementController only manage username and email.

---
## Apps Needed

Add JavaFX and jBCrypt libraries:

Download JavaFX SDK 25 from https://openjfx.io

Download jBCrypt 0.4

Add both to your project libraries in IntelliJ or your IDE.

Configure VM options for JavaFX (IntelliJ):
--module-path "C:\javafx-sdk-25\lib" --add-modules javafx.controls,javafx.fxml

Run MainApp.java

---

## Project Structure

Deskapp/
│
├─ src/
│   ├─ Controllers/
│   │   ├─ ManagementController.java
│   │   └─ DashboardController.java
│   ├─ Main/
│   │   └─ MainApp.java
│   ├─ Resources/
│   │   └─ View/
│   │       ├─ Management.fxml
│   │       └─ Dashboard.fxml
│   └─ ...
│
├─ lib/
│   ├─ jbcrypt-0.4.jar
│   └─ javafx-sdk-25 (optional if local)
│
├─ README.md

---

## Dependencies

- Java 25

- JavaFX 25

- MySQL 8+

- jBCrypt 0.4

 ## Notes

- The password field is mandatory in the database for compatibility with the settings page, but CRUD operations in ManagementController do not modify passwords.

- Make sure your MySQL user has permissions to create, read, update, and delete rows.

- The Management page is focused on name and email only; password updates are handled separately.


## License

Proprietary License – This project is not free to use, modify, or distribute without explicit permission from the author.

© 2025 Omar Jomni. All rights reserved.

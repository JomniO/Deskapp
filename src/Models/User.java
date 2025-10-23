package Models;

public class User {
    private int id;
    private String username;
    private String email;
    private String password;
    private String role;
    private String image;

    public User(int id, String username, String email, String password, String role, String image) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.image = image;
    }

    // Getters and setters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getImage() { return image; }

    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public void setImage(String image) { this.image = image; }
}

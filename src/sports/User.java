package sports;

public class User {
    private String username;
    private String password;
    private String role; // "student", "teacher", "sportshead", "admin"
    private String fullName;

    public User(String username, String password, String role, String fullName) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.fullName = fullName;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole()     { return role; }
    public String getFullName() { return fullName; }

    public void setPassword(String password) { this.password = password; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    @Override
    public String toString() { return fullName + " (" + role + ")"; }
}
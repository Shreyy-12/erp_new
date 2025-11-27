package university.management.system.auth;

// A simple class to hold the user's data after logging in.
public class UserSession {
    private int userId;
    private String role;

    public UserSession(int userId, String role) {
        this.userId = userId;
        this.role = role;
    }

    public int getUserId() { return userId; }
    public String getRole() { return role; }
}
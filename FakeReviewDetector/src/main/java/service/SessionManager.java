package service;

import model.User;

/**
 * Manages the current logged-in user session.
 * OOP: Singleton Pattern, Session State
 */
public class SessionManager {
    private static SessionManager instance;
    private User currentUser;
    private long loginTime;

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        this.loginTime = System.currentTimeMillis();
    }

    public User getCurrentUser() { return currentUser; }

    public boolean isLoggedIn() { return currentUser != null; }

    public boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == User.Role.ADMIN;
    }

    public boolean isAnalystOrAdmin() {
        return currentUser != null &&
            (currentUser.getRole() == User.Role.ANALYST || currentUser.getRole() == User.Role.ADMIN);
    }

    public long getSessionDurationMinutes() {
        return (System.currentTimeMillis() - loginTime) / 60000;
    }

    public void logout() {
        System.out.println("[Session] User " + (currentUser != null ? currentUser.getUsername() : "?") + " logged out.");
        currentUser = null;
        loginTime = 0;
    }
}

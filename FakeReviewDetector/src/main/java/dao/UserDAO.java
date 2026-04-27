package dao;

import model.User;
import util.DatabaseConnection;
import util.PasswordUtil;

import java.util.*;

/**
 * UserDAO using pure file-based storage. No external JAR needed.
 */
public class UserDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    // Columns: user_id,username,email,password_hash,full_name,role,created_at,last_login,is_active

    public boolean registerUser(User user) {
        try {
            String id = db.nextId("user_id");
            user.setUserId(Integer.parseInt(id));
            String row = id + ","
                + user.getUsername() + ","
                + user.getEmail() + ","
                + user.getPasswordHash() + ","
                + DatabaseConnection.esc(user.getFullName()) + ","
                + user.getRole().name() + ","
                + DatabaseConnection.getNow() + ",,"
                + true;
            db.appendRow(DatabaseConnection.USERS_FILE, row);
            return true;
        } catch (Exception e) {
            System.err.println("[UserDAO] Register error: " + e.getMessage());
            return false;
        }
    }

    public Optional<User> login(String username, String password) {
        for (String[] row : db.readAll(DatabaseConnection.USERS_FILE)) {
            if (row.length < 9) continue;
            if (row[1].equalsIgnoreCase(username) && row[8].equals("true")) {
                String storedHash = row[3];
                if (PasswordUtil.verifyPassword(password, storedHash)) {
                    User u = mapRow(row);
                    updateLastLogin(u.getUserId());
                    return Optional.of(u);
                }
            }
        }
        return Optional.empty();
    }

    public boolean usernameExists(String username) {
        for (String[] row : db.readAll(DatabaseConnection.USERS_FILE)) {
            if (row.length > 1 && row[1].equalsIgnoreCase(username)) return true;
        }
        return false;
    }

    public boolean emailExists(String email) {
        for (String[] row : db.readAll(DatabaseConnection.USERS_FILE)) {
            if (row.length > 2 && row[2].equalsIgnoreCase(email)) return true;
        }
        return false;
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        for (String[] row : db.readAll(DatabaseConnection.USERS_FILE)) {
            if (row.length >= 9) users.add(mapRow(row));
        }
        return users;
    }

    public int getTotalUsers() {
        return db.readAll(DatabaseConnection.USERS_FILE).size();
    }

    private void updateLastLogin(int userId) {
        List<String[]> all = db.readAll(DatabaseConnection.USERS_FILE);
        List<String> updated = new ArrayList<>();
        String header = "user_id,username,email,password_hash,full_name,role,created_at,last_login,is_active";
        for (String[] row : all) {
            if (row.length >= 9 && row[0].equals(String.valueOf(userId))) {
                row[7] = DatabaseConnection.getNow();
            }
            updated.add(String.join(",", row));
        }
        db.writeAll(DatabaseConnection.USERS_FILE, header, updated);
    }

    private User mapRow(String[] row) {
        User u = new User();
        u.setUserId(Integer.parseInt(row[0].trim()));
        u.setUsername(row[1].trim());
        u.setEmail(row[2].trim());
        u.setPasswordHash(row[3].trim());
        u.setFullName(DatabaseConnection.unesc(row[4].trim()));
        try { u.setRole(User.Role.valueOf(row[5].trim())); }
        catch (Exception e) { u.setRole(User.Role.VIEWER); }
        u.setActive("true".equalsIgnoreCase(row[8].trim()));
        return u;
    }
}

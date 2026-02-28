package repo;


import model.User;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

public class UserRepository {

    private final DataSource ds;

    public UserRepository(DataSource ds) {
        this.ds = ds;
    }

    public void createTables() throws SQLException {
        try (Connection c = ds.getConnection();
             Statement st = c.createStatement()) {

            st.execute("""
                CREATE TABLE IF NOT EXISTS users (
                  id INT AUTO_INCREMENT PRIMARY KEY,
                  username VARCHAR(30) UNIQUE NOT NULL,
                  password_hash VARCHAR(100) NOT NULL,
                  firstname VARCHAR(30) NOT NULL,
                  lastname VARCHAR(30) NOT NULL,
                  photo VARCHAR(1000) NOT NULL
                )
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS likes (
                  id INT AUTO_INCREMENT PRIMARY KEY,
                  from_user INT NOT NULL,
                  to_user INT NOT NULL,
                  choice BOOLEAN NOT NULL,
                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                  UNIQUE KEY uniq_like (from_user, to_user),
                  FOREIGN KEY (from_user) REFERENCES users(id),
                  FOREIGN KEY (to_user) REFERENCES users(id)
                )
            """);


            st.execute("""
                CREATE TABLE IF NOT EXISTS dialogs (
                  id INT AUTO_INCREMENT PRIMARY KEY,
                  user1 INT NOT NULL,
                  user2 INT NOT NULL,
                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                  UNIQUE KEY uniq_pair (user1, user2),
                  FOREIGN KEY (user1) REFERENCES users(id),
                  FOREIGN KEY (user2) REFERENCES users(id)
                )
            """);
            st.execute("""
                CREATE TABLE IF NOT EXISTS messages (
                  id INT AUTO_INCREMENT PRIMARY KEY,
                  dialog_id INT NOT NULL,
                  user_id INT NOT NULL,
                  message TEXT NOT NULL,
                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                  FOREIGN KEY (dialog_id) REFERENCES dialogs(id),
                  FOREIGN KEY (user_id) REFERENCES users(id)
                )
            """);
        }
    }

    public void saveUser(User u) throws SQLException {
        String sql = """
            INSERT INTO users(username, password_hash, firstname, lastname, photo)
            VALUES (?, ?, ?, ?, ?)
        """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getFirstName());
            ps.setString(4, u.getLastName());
            ps.setString(5, u.getPhotoUrl());
            ps.executeUpdate();
        }
    }

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return null;

            return new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password_hash"),
                    rs.getString("firstname"),
                    rs.getString("lastname"),
                    rs.getString("photo")
            );
        }
    }

    public List<User> getAllUsersExcept(int currentUserId) throws SQLException {
        String sql = "SELECT * FROM users WHERE id <> ?";
        List<User> list = new ArrayList<>();

        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, currentUserId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        null,
                        rs.getString("firstname"),
                        rs.getString("lastname"),
                        rs.getString("photo")
                ));
            }
        }
        return list;
    }

    public void saveLike(int fromUserId, int toUserId, boolean choice) throws SQLException {
        String sql = """
            INSERT INTO likes(from_user, to_user, choice)
            VALUES (?, ?, ?)
            ON DUPLICATE KEY UPDATE choice = VALUES(choice)
        """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, fromUserId);
            ps.setInt(2, toUserId);
            ps.setBoolean(3, choice);
            ps.executeUpdate();
        }
    }

    public boolean isMatch(int a, int b) throws SQLException {
        String sql = """
            SELECT
              (SELECT choice FROM likes WHERE from_user=? AND to_user=?) AS a_to_b,
              (SELECT choice FROM likes WHERE from_user=? AND to_user=?) AS b_to_a
        """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, a);
            ps.setInt(2, b);
            ps.setInt(3, b);
            ps.setInt(4, a);

            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return false;

            Boolean aToB = (Boolean) rs.getObject("a_to_b");
            Boolean bToA = (Boolean) rs.getObject("b_to_a");
            return Boolean.TRUE.equals(aToB) && Boolean.TRUE.equals(bToA);
        }
    }

    public int getOrCreateDialog(int a, int b) throws SQLException {
        int user1 = Math.min(a, b);
        int user2 = Math.max(a, b);

        String select = "SELECT id FROM dialogs WHERE user1=? AND user2=?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(select)) {
            ps.setInt(1, user1);
            ps.setInt(2, user2);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        }

        String insert = "INSERT INTO dialogs(user1, user2) VALUES (?, ?)";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, user1);
            ps.setInt(2, user2);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            return keys.getInt(1);
        }
    }

    public List<Map<String, Object>> getDialogsForUser(int userId) throws SQLException {
        String sql = """
            SELECT d.id AS dialog_id,
                   u.id, u.username, u.firstname, u.lastname, u.photo
            FROM dialogs d
            JOIN users u
              ON (u.id = d.user1 AND d.user2 = ?)
              OR (u.id = d.user2 AND d.user1 = ?)
        """;
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, userId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("dialogId", rs.getInt("dialog_id"));
                row.put("user", new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        null,
                        rs.getString("firstname"),
                        rs.getString("lastname"),
                        rs.getString("photo")
                ));
                list.add(row);
            }
        }
        return list;
    }

    public List<Map<String, Object>> getMessages(int dialogId) throws SQLException {
        String sql = """
            SELECT u.id, u.username, u.firstname, u.lastname, u.photo, m.message, m.created_at
            FROM messages m
            JOIN users u ON u.id = m.user_id
            WHERE m.dialog_id = ?
            ORDER BY m.created_at
        """;
        List<Map<String, Object>> messages = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, dialogId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, Object> msg = new HashMap<>();
                msg.put("user", new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        null,
                        rs.getString("firstname"),
                        rs.getString("lastname"),
                        rs.getString("photo")
                ));
                msg.put("message", rs.getString("message"));
                msg.put("created_at", rs.getTimestamp("created_at"));
                messages.add(msg);
            }
        }
        return messages;
    }

    public void sendMessage(int dialogId, int userId, String text) throws SQLException {
        String sql = "INSERT INTO messages(dialog_id, user_id, message) VALUES (?, ?, ?)";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, dialogId);
            ps.setInt(2, userId);
            ps.setString(3, text);
            ps.executeUpdate();
        }
    }
}

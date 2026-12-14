package service;
import database.DatabaseConnection;
import model.Announcement;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class AnnouncementManager {
   public boolean createAnnouncement(String title, String message, int createdBy, boolean isPublished) throws SQLException {
       String sql = "INSERT INTO announcements (title, message, created_by, is_published) VALUES (?, ?, ?, ?)";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           stmt.setString(1, title);
           stmt.setString(2, message);
           stmt.setInt(3, createdBy);
           stmt.setBoolean(4, isPublished);
           return stmt.executeUpdate() > 0;
       }
   }
   public boolean updateAnnouncement(int announcementId, String title, String message, boolean isPublished) throws SQLException {
       String sql = "UPDATE announcements SET title = ?, message = ?, is_published = ? WHERE announcement_id = ?";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           stmt.setString(1, title);
           stmt.setString(2, message);
           stmt.setBoolean(3, isPublished);
           stmt.setInt(4, announcementId);
           return stmt.executeUpdate() > 0;
       }
   }
   public boolean deleteAnnouncement(int announcementId) throws SQLException {
       String sql = "DELETE FROM announcements WHERE announcement_id = ?";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           stmt.setInt(1, announcementId);
           return stmt.executeUpdate() > 0;
       }
   }
   public List<Announcement> getPublishedAnnouncements() throws SQLException {
       return queryAnnouncements("SELECT * FROM announcements WHERE is_published = TRUE ORDER BY date_posted DESC");
   }
   public List<Announcement> getAllAnnouncements() throws SQLException {
       return queryAnnouncements("SELECT * FROM announcements ORDER BY date_posted DESC");
   }
   private List<Announcement> queryAnnouncements(String sql) throws SQLException {
       List<Announcement> list = new ArrayList<>();
       try (Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
           while (rs.next()) {
               list.add(new Announcement(
                   rs.getInt("announcement_id"),
                   rs.getString("title"),
                   rs.getString("message"),
                   rs.getInt("created_by"),
                   rs.getTimestamp("date_posted"),
                   rs.getBoolean("is_published")
               ));
           }
       }
       return list;
   }
}


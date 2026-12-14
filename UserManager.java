package service;
import database.DatabaseConnection;
import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class UserManager {
   public boolean isValidSrCode(String srCode) {
       return srCode != null && srCode.matches("\\d{2}-\\d{5}");
   }
   public boolean registerStudent(String fullName, String srCode, String username, String password) throws SQLException {
       String checkSql = "SELECT user_id FROM users WHERE username = ? OR sr_code = ?";
       String insertSql = "INSERT INTO users (full_name, username, password, role, sr_code) VALUES (?, ?, ?, 'STUDENT', ?)";
       try (Connection conn = DatabaseConnection.getConnection()) {
           try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
               checkStmt.setString(1, username);
               checkStmt.setString(2, srCode);
               ResultSet rs = checkStmt.executeQuery();
               if (rs.next()) {
                   return false;
               }
           }
           try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
               insertStmt.setString(1, fullName);
               insertStmt.setString(2, username);
               insertStmt.setString(3, password);
               insertStmt.setString(4, srCode);
               return insertStmt.executeUpdate() > 0;
           }
       }
   }
   public User authenticate(String username, String password) throws SQLException {
       String sql = "SELECT user_id, full_name, username, role, sr_code FROM users WHERE username = ? AND password = ?";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           stmt.setString(1, username);
           stmt.setString(2, password);
           ResultSet rs = stmt.executeQuery();
           if (!rs.next()) {
               return null;
           }
           int id = rs.getInt("user_id");
           String fullName = rs.getString("full_name");
           String role = rs.getString("role");
           String srCode = rs.getString("sr_code");
           return switch (role) {
               case "STUDENT" -> new Student(id, fullName, username, srCode);
               case "DOCTOR"  -> new Doctor(id, fullName, username);
               case "DENTIST" -> new Dentist(id, fullName, username);
               case "ADMIN"   -> new Admin(id, fullName, username);
               default        -> null;
           };
       }
   }
   public List<User> getProvidersByRole(String role) throws SQLException {
       List<User> list = new ArrayList<>();
       String sql = "SELECT user_id, full_name, username, role FROM users WHERE role = ? ORDER BY full_name";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           stmt.setString(1, role);
           ResultSet rs = stmt.executeQuery();
           while (rs.next()) {
           	int id = rs.getInt("user_id");
               String name = rs.getString("full_name");
               String uname = rs.getString("username");
               String r = rs.getString("role");
               if ("DOCTOR".equalsIgnoreCase(r)) {
                   list.add(new Doctor(id, name, uname));
               } else if ("DENTIST".equalsIgnoreCase(r)) {
                   list.add(new Dentist(id, name, uname));
               }
           }
       }
       return list;
   }
   public List<Student> getAllStudents() throws SQLException {
       List<Student> students = new ArrayList<>();
       String sql = "SELECT user_id, full_name, username, sr_code FROM users WHERE role = 'STUDENT' ORDER BY full_name";
       try (Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
           while (rs.next()) {
               students.add(new Student(
                   rs.getInt("user_id"),
                   rs.getString("full_name"),
                   rs.getString("username"),
                   rs.getString("sr_code")
               ));
           }
       }
      
       return students;
   }
   public List<User> getAllManageableUsers() throws SQLException {
       List<User> list = new ArrayList<>();
       String sql = "SELECT user_id, full_name, username, role, sr_code FROM users " +
                    "WHERE role <> 'ADMIN' ORDER BY role ASC, sr_code ASC, full_name ASC";
       try (Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
           while (rs.next()) {
               int id = rs.getInt("user_id");
               String fullName = rs.getString("full_name");
               String username = rs.getString("username");
               String role = rs.getString("role");
               String srCode = rs.getString("sr_code");
               if ("STUDENT".equalsIgnoreCase(role)) {
                   list.add(new Student(id, fullName, username, srCode));
               } else if ("DOCTOR".equalsIgnoreCase(role)) {
                   list.add(new Doctor(id, fullName, username));
               } else if ("DENTIST".equalsIgnoreCase(role)) {
                   list.add(new Dentist(id, fullName, username));
               }
           }
       }
       return list;
   }
   public boolean changeUserPassword(int userId, String newPassword) throws SQLException {
       String sql = "UPDATE users SET password = ? WHERE user_id = ?";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           stmt.setString(1, newPassword);
           stmt.setInt(2, userId);
           return stmt.executeUpdate() > 0;
       }
   }
   public int deleteUsersByIds(List<Integer> userIds) throws SQLException {
       if (userIds == null || userIds.isEmpty()) return 0;
       String delAppts = "DELETE FROM appointments WHERE student_id = ? OR provider_id = ?";
       String delSched = "DELETE FROM provider_schedules WHERE provider_id = ?";
       String delUser  = "DELETE FROM users WHERE user_id = ? AND role <> 'ADMIN'";
       int deleted = 0;
       try (Connection conn = DatabaseConnection.getConnection()) {
           conn.setAutoCommit(false);
           try (PreparedStatement psAppt = conn.prepareStatement(delAppts);
                PreparedStatement psSched = conn.prepareStatement(delSched);
                PreparedStatement psUser = conn.prepareStatement(delUser)) {
               for (Integer id : userIds) {
                   psAppt.setInt(1, id);
                   psAppt.setInt(2, id);
                   psAppt.executeUpdate();
                   psSched.setInt(1, id);
                   psSched.executeUpdate();
                   psUser.setInt(1, id);
                   deleted += psUser.executeUpdate();
               }
               conn.commit();
           } catch (SQLException ex) {
               conn.rollback();
               throw ex;
           } finally {
               conn.setAutoCommit(true);
           }
       }
       return deleted;
   }
   public int countStudentsByBatchPrefix(String twoDigitYear) throws SQLException {
       String sql = "SELECT COUNT(*) FROM users WHERE role = 'STUDENT' AND sr_code LIKE ?";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           stmt.setString(1, twoDigitYear + "-%");
           ResultSet rs = stmt.executeQuery();
           return rs.next() ? rs.getInt(1) : 0;
       }
   }
   public int deleteStudentsByBatchPrefix(String twoDigitYear) throws SQLException {
       String findIds = "SELECT user_id FROM users WHERE role = 'STUDENT' AND sr_code LIKE ?";
       List<Integer> ids = new ArrayList<>();
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(findIds)) {
           stmt.setString(1, twoDigitYear + "-%");
           ResultSet rs = stmt.executeQuery();
           while (rs.next()) {
               ids.add(rs.getInt("user_id"));
           }
       }
       return deleteUsersByIds(ids);
   }
}


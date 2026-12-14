package service;
import database.DatabaseConnection;
import model.Appointment;
import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
public class AppointmentManager {
   public List<Time> getAvailableSlots(int providerId, Date date) throws SQLException {
       List<Time> slots = new ArrayList<>();
       String sql = "SELECT start_time FROM provider_schedules " +
                    "WHERE provider_id = ? AND available_date = ? AND is_available = TRUE ORDER BY start_time ASC";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           stmt.setInt(1, providerId);
           stmt.setDate(2, date);
           ResultSet rs = stmt.executeQuery();
           while (rs.next()) {
               slots.add(rs.getTime("start_time"));
           }
       }
       return slots;
   }
   public List<Object[]> getAllSchedules() throws SQLException {
       List<Object[]> rows = new ArrayList<>();
       String sql = "SELECT ps.provider_id, u.full_name, u.role, ps.available_date, ps.start_time, ps.end_time, ps.is_available " +
                    "FROM provider_schedules ps JOIN users u ON ps.provider_id = u.user_id " +
                    "ORDER BY ps.available_date ASC, ps.start_time ASC, u.full_name ASC";
       try (Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
           while (rs.next()) {
               rows.add(new Object[]{
                   rs.getInt("provider_id"),
                   rs.getString("full_name"),
                   rs.getString("role"),
                   rs.getDate("available_date"),
                   rs.getTime("start_time"),
                   rs.getTime("end_time"),
                   rs.getBoolean("is_available") ? "Yes" : "No"
               });
           }
       }
       return rows;
   }
   public boolean addScheduleSlot(int providerId, Date date, Time startTime, Time endTime, boolean available) throws SQLException {
       String checkSql = "SELECT 1 FROM provider_schedules WHERE provider_id = ? AND available_date = ? AND start_time = ?";
       String insertSql = "INSERT INTO provider_schedules (provider_id, available_date, start_time, end_time, is_available) VALUES (?, ?, ?, ?, ?)";
       try (Connection conn = DatabaseConnection.getConnection()) {
           try (PreparedStatement check = conn.prepareStatement(checkSql)) {
               check.setInt(1, providerId);
               check.setDate(2, date);
               check.setTime(3, startTime);
               if (check.executeQuery().next()) return false;
           }
           try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
               insert.setInt(1, providerId);
               insert.setDate(2, date);
               insert.setTime(3, startTime);
               insert.setTime(4, endTime);
               insert.setBoolean(5, available);
               return insert.executeUpdate() > 0;
           }
       }
   }
   public int generateIntervalSlots(int providerId, Date date, LocalTime openTime, LocalTime closeTime, int intervalMinutes) throws SQLException {
       String existingSql = "SELECT COUNT(*) AS total_slots, SUM(CASE WHEN is_available = TRUE THEN 1 ELSE 0 END) AS open_slots " +
                            "FROM provider_schedules WHERE provider_id = ? AND available_date = ?";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement check = conn.prepareStatement(existingSql)) {
           check.setInt(1, providerId);
           check.setDate(2, date);
           ResultSet rs = check.executeQuery();
           if (rs.next() && (rs.getInt("total_slots") > 0 || rs.getInt("open_slots") > 0)) {
               return -1;
           }
       }
       int created = 0;
       LocalTime cursor = openTime;
       while (!cursor.plusMinutes(intervalMinutes).isAfter(closeTime)) {
           LocalTime next = cursor.plusMinutes(intervalMinutes);
           if (addScheduleSlot(providerId, date, Time.valueOf(cursor), Time.valueOf(next), true)) {
               created++;
           }
           cursor = next;
       }
       return created;
   }
   public boolean deleteScheduleSlot(int providerId, Date date, Time startTime) throws SQLException {
       String sql = "DELETE FROM provider_schedules WHERE provider_id = ? AND available_date = ? AND start_time = ?";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           stmt.setInt(1, providerId);
           stmt.setDate(2, date);
           stmt.setTime(3, startTime);
           return stmt.executeUpdate() > 0;
       }
   }
   public int blockDateForProvider(int providerId, Date date) throws SQLException {
       String sql = "UPDATE provider_schedules SET is_available = FALSE WHERE provider_id = ? AND available_date = ?";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           stmt.setInt(1, providerId);
           stmt.setDate(2, date);
           return stmt.executeUpdate();
       }
   }
   public boolean bookAppointment(int studentId, int providerId, String serviceType,
                                  Date date, Time time, String reason) throws SQLException {
       String sameRoleSameDaySql = "SELECT a.appointment_id FROM appointments a " +
                                   "JOIN users p ON a.provider_id = p.user_id " +
                                   "JOIN users target_p ON target_p.user_id = ? " +
                                   "WHERE a.student_id = ? AND a.appointment_date = ? " +
                                   "AND p.role = target_p.role AND p.role IN ('DOCTOR', 'DENTIST') " +
                                   "AND a.status <> 'CANCELLED'";
       String overlapSql = "SELECT appointment_id FROM appointments " +
                           "WHERE student_id = ? AND appointment_date = ? AND appointment_time = ? AND status <> 'CANCELLED'";
       String checkSql = "SELECT is_available FROM provider_schedules " +
                         "WHERE provider_id = ? AND available_date = ? AND start_time = ? AND is_available = TRUE FOR UPDATE";
       String lockSql = "UPDATE provider_schedules SET is_available = FALSE WHERE provider_id = ? AND available_date = ? AND start_time = ?";
       String insertSql = "INSERT INTO appointments (student_id, provider_id, service_type, appointment_date, appointment_time, reason, status) " +
                          "VALUES (?, ?, ?, ?, ?, ?, 'PENDING')";
       try (Connection conn = DatabaseConnection.getConnection()) {
           conn.setAutoCommit(false);
           try {
               try (PreparedStatement roleDayStmt = conn.prepareStatement(sameRoleSameDaySql)) {
                   roleDayStmt.setInt(1, providerId);
                   roleDayStmt.setInt(2, studentId);
                   roleDayStmt.setDate(3, date);
                   if (roleDayStmt.executeQuery().next()) { conn.rollback(); return false; }
               }
               try (PreparedStatement overlapStmt = conn.prepareStatement(overlapSql)) {
                   overlapStmt.setInt(1, studentId);
                   overlapStmt.setDate(2, date);
                   overlapStmt.setTime(3, time);
                   if (overlapStmt.executeQuery().next()) { conn.rollback(); return false; }
               }
               try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                   checkStmt.setInt(1, providerId);
                   checkStmt.setDate(2, date);
                   checkStmt.setTime(3, time);
                   if (!checkStmt.executeQuery().next()) { conn.rollback(); return false; }
               }
               try (PreparedStatement lockStmt = conn.prepareStatement(lockSql);
                    PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                   lockStmt.setInt(1, providerId);
                   lockStmt.setDate(2, date);
                   lockStmt.setTime(3, time);
                   if (lockStmt.executeUpdate() == 0) { conn.rollback(); return false; }
                   insertStmt.setInt(1, studentId);
                   insertStmt.setInt(2, providerId);
                   insertStmt.setString(3, serviceType);
                   insertStmt.setDate(4, date);
                   insertStmt.setTime(5, time);
                   insertStmt.setString(6, reason);
                   insertStmt.executeUpdate();
               }
               conn.commit();
               return true;
           } catch (SQLException ex) {
               conn.rollback();
               throw ex;
           } finally {
               conn.setAutoCommit(true);
           }
       }
   }
   public boolean addWalkIn(Integer studentId, String walkInName, String walkInSrCode,
                            int providerId, String serviceType, String reason) throws SQLException {
       String sql = "INSERT INTO appointments (student_id, walk_in_name, walk_in_sr_code, provider_id, service_type, appointment_date, appointment_time, reason, status) " +
                    "VALUES (?, ?, ?, ?, ?, CURDATE(), CURTIME(), ?, 'WALK_IN')";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           if (studentId != null) stmt.setInt(1, studentId);
           else stmt.setNull(1, Types.INTEGER);
           stmt.setString(2, walkInName);
           stmt.setString(3, walkInSrCode);
           stmt.setInt(4, providerId);
           stmt.setString(5, serviceType);
           stmt.setString(6, reason);
           return stmt.executeUpdate() > 0;
       }
   }
   public boolean updateStatus(int appointmentId, String newStatus) throws SQLException {
       String sql = "UPDATE appointments SET status = ? WHERE appointment_id = ?";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           stmt.setString(1, newStatus);
           stmt.setInt(2, appointmentId);
           return stmt.executeUpdate() > 0;
       }
   }
   public boolean completeAppointmentByProvider(int appointmentId, int providerId) throws SQLException {
       String sql = "UPDATE appointments SET status = 'COMPLETED' " +
                    "WHERE appointment_id = ? AND provider_id = ? AND status IN ('CONFIRMED', 'WALK_IN')";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           stmt.setInt(1, appointmentId);
           stmt.setInt(2, providerId);
           return stmt.executeUpdate() > 0;
       }
   }
   public int deleteAppointmentsByStatuses(List<Integer> appointmentIds, List<String> allowedStatuses) throws SQLException {
       if (appointmentIds == null || appointmentIds.isEmpty() || allowedStatuses == null || allowedStatuses.isEmpty()) {
           return 0;
       }
       StringBuilder placeholders = new StringBuilder();
       for (int i = 0; i < allowedStatuses.size(); i++) {
           if (i > 0) placeholders.append(", ");
           placeholders.append("?");
       }
       String sql = "DELETE FROM appointments WHERE appointment_id = ? AND status IN (" + placeholders + ")";
       int deleted = 0;
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           conn.setAutoCommit(false);
           try {
               for (Integer id : appointmentIds) {
                   stmt.setInt(1, id);
                   for (int i = 0; i < allowedStatuses.size(); i++) {
                       stmt.setString(i + 2, allowedStatuses.get(i));
                   }
                   deleted += stmt.executeUpdate();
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
   public boolean cancelAndReleaseSlot(int appointmentId) throws SQLException {
       String selectSql = "SELECT provider_id, appointment_date, appointment_time FROM appointments WHERE appointment_id = ?";
       String updateApptSql = "UPDATE appointments SET status = 'CANCELLED' WHERE appointment_id = ?";
       String releaseSlotSql = "UPDATE provider_schedules SET is_available = TRUE WHERE provider_id = ? AND available_date = ? AND start_time = ?";
       try (Connection conn = DatabaseConnection.getConnection()) {
           conn.setAutoCommit(false);
           try {
               int providerId;
               Date date;
               Time time;
               try (PreparedStatement sel = conn.prepareStatement(selectSql)) {
                   sel.setInt(1, appointmentId);
                   ResultSet rs = sel.executeQuery();
                   if (!rs.next()) { conn.rollback(); return false; }
                   providerId = rs.getInt("provider_id");
                   date = rs.getDate("appointment_date");
                   time = rs.getTime("appointment_time");
               }
               try (PreparedStatement upd = conn.prepareStatement(updateApptSql);
                    PreparedStatement rel = conn.prepareStatement(releaseSlotSql)) {
                   upd.setInt(1, appointmentId);
                   upd.executeUpdate();
                   rel.setInt(1, providerId);
                   rel.setDate(2, date);
                   rel.setTime(3, time);
                   rel.executeUpdate();
               }
               conn.commit();
               return true;
           } catch (SQLException ex) {
               conn.rollback();
               throw ex;
           } finally {
               conn.setAutoCommit(true);
           }
       }
   }
   public List<Appointment> getAppointmentsByStudent(int studentId) throws SQLException {
       String sql = "SELECT a.*, s.full_name AS student_name, s.sr_code AS student_sr_code, p.full_name AS provider_name " +
                    "FROM appointments a LEFT JOIN users s ON a.student_id = s.user_id " +
                    "JOIN users p ON a.provider_id = p.user_id " +
                    "WHERE a.student_id = ? ORDER BY a.appointment_date ASC, a.appointment_time ASC";
       return queryBySingleInt(sql, studentId);
   }
   public List<Appointment> getProviderDailyQueue(int providerId, Date date) throws SQLException {
       List<Appointment> list = new ArrayList<>();
       String sql = "SELECT a.*, s.full_name AS student_name, s.sr_code AS student_sr_code, p.full_name AS provider_name " +
                    "FROM appointments a LEFT JOIN users s ON a.student_id = s.user_id " +
                    "JOIN users p ON a.provider_id = p.user_id " +
                    "WHERE a.provider_id = ? AND a.appointment_date = ? AND a.status IN ('WALK_IN', 'CONFIRMED', 'PENDING') " +
                    "ORDER BY CASE WHEN a.status = 'WALK_IN' THEN 0 ELSE 1 END, a.appointment_date ASC, a.appointment_time ASC";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           stmt.setInt(1, providerId);
           stmt.setDate(2, date);
           ResultSet rs = stmt.executeQuery();
           while (rs.next()) list.add(mapRow(rs));
       }
       return list;
   }
   public List<Appointment> getAppointmentsByStatus(String statusFilter) throws SQLException {
       List<Appointment> list = new ArrayList<>();
       boolean all = statusFilter == null || "ALL".equalsIgnoreCase(statusFilter);
       String sql = all
           ? "SELECT a.*, s.full_name AS student_name, s.sr_code AS student_sr_code, p.full_name AS provider_name " +
             "FROM appointments a LEFT JOIN users s ON a.student_id = s.user_id " +
             "JOIN users p ON a.provider_id = p.user_id ORDER BY a.appointment_date ASC, a.appointment_time ASC"
           : "SELECT a.*, s.full_name AS student_name, s.sr_code AS student_sr_code, p.full_name AS provider_name " +
             "FROM appointments a LEFT JOIN users s ON a.student_id = s.user_id " +
             "JOIN users p ON a.provider_id = p.user_id WHERE a.status = ? ORDER BY a.appointment_date ASC, a.appointment_time ASC";
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           if (!all) stmt.setString(1, statusFilter);
           ResultSet rs = stmt.executeQuery();
           while (rs.next()) list.add(mapRow(rs));
       }
       return list;
   }
   private List<Appointment> queryBySingleInt(String sql, int param) throws SQLException {
       List<Appointment> list = new ArrayList<>();
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           stmt.setInt(1, param);
           ResultSet rs = stmt.executeQuery();
           while (rs.next()) list.add(mapRow(rs));
       }
       return list;
   }
   private Appointment mapRow(ResultSet rs) throws SQLException {
       return new Appointment(
           rs.getInt("appointment_id"),
           rs.getInt("student_id"),
           rs.getString("student_name"),
           rs.getString("student_sr_code"),
           rs.getString("walk_in_name"),
           rs.getString("walk_in_sr_code"),
           rs.getInt("provider_id"),
           rs.getString("provider_name"),
           rs.getString("service_type"),
           rs.getDate("appointment_date"),
           rs.getTime("appointment_time"),
           rs.getString("reason"),
           rs.getString("status")
       );
   }
	public boolean deleteCompletedAppointment(int apptId) {
		// TODO Auto-generated method stub
		return false;
	}
	
	public int deleteSchedulesByDate(Integer providerIdOrNull, Date date) throws SQLException {
       String checkBookedSql = (providerIdOrNull != null)
           ? "SELECT COUNT(*) FROM appointments WHERE provider_id = ? AND appointment_date = ? AND status IN ('PENDING', 'CONFIRMED')"
           : "SELECT COUNT(*) FROM appointments WHERE appointment_date = ? AND status IN ('PENDING', 'CONFIRMED')";
       String deleteSql = (providerIdOrNull != null)
           ? "DELETE FROM provider_schedules WHERE provider_id = ? AND available_date = ?"
           : "DELETE FROM provider_schedules WHERE available_date = ?";
       try (Connection conn = DatabaseConnection.getConnection()) {
           try (PreparedStatement chk = conn.prepareStatement(checkBookedSql)) {
               if (providerIdOrNull != null) {
                   chk.setInt(1, providerIdOrNull);
                   chk.setDate(2, date);
               } else {
                   chk.setDate(1, date);
               }
               ResultSet rs = chk.executeQuery();
               if (rs.next() && rs.getInt(1) > 0) {
                   throw new SQLException("Cannot delete date " + date + ": there are active PENDING or CONFIRMED appointments booked.");
               }
           }
           try (PreparedStatement del = conn.prepareStatement(deleteSql)) {
               if (providerIdOrNull != null) {
                   del.setInt(1, providerIdOrNull);
                   del.setDate(2, date);
               } else {
                   del.setDate(1, date);
               }
               return del.executeUpdate();
           }
       }
   }
}


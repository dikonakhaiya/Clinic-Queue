package model;
import ui.StudentDashboard;
public class Student extends User {
   private final String srCode;
   public Student(int userId, String fullName, String username, String srCode) {
       super(userId, fullName, username, "STUDENT");
       this.srCode = srCode;
   }
   public String getSrCode() {
       return srCode;
   }
   @Override
   public void openDashboard() {
       new StudentDashboard(this).setVisible(true);
   }
   @Override
   public String toString() {
       return fullName + " [" + srCode + "]";
   }
}


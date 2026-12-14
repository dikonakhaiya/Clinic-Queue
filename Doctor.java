package model;
import ui.DoctorDashboard;
public class Doctor extends User {
   public Doctor(int userId, String fullName, String username) {
       super(userId, fullName, username, "DOCTOR");
   }
   @Override
   public void openDashboard() {
       new DoctorDashboard(this).setVisible(true);
   }
}


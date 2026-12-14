package model;
import ui.DentistDashboard;
public class Dentist extends User {
   public Dentist(int userId, String fullName, String username) {
       super(userId, fullName, username, "DENTIST");
   }
   @Override
   public void openDashboard() {
       new DentistDashboard(this).setVisible(true);
   }
}

package model;
import ui.AdminDashboard;
public class Admin extends User {
   public Admin(int userId, String fullName, String username) {
       super(userId, fullName, username, "ADMIN");
   }
   @Override
   public void openDashboard() {
       new AdminDashboard(this).setVisible(true);
   }
}


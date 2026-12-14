package model;
public abstract class User {
   protected int userId;
   protected String fullName;
   protected String username;
   protected String role;
   public User(int userId, String fullName, String username, String role) {
       this.userId = userId;
       this.fullName = fullName;
       this.username = username;
       this.role = role;
   }
   public int getUserId() { return userId; }
   public String getFullName() { return fullName; }
   public String getUsername() { return username; }
   public String getRole() { return role; }
   public abstract void openDashboard();
   @Override
   public String toString() {
       return fullName + " (" + role + ")";
   }
}


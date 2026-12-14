package model;
import java.sql.Date;
import java.sql.Time;
public class Appointment {
   private int appointmentId;
   private int studentId;
   private String studentName;
   private String studentSrCode;
   private String walkInName;
   private String walkInSrCode;
   private int providerId;
   private String providerName;
   private String serviceType;
   private Date appointmentDate;
   private Time appointmentTime;
   private String reason;
   private String status;
   public Appointment(int appointmentId, int studentId, int providerId, String serviceType,
                      Date appointmentDate, Time appointmentTime, String reason, String status) {
       this(appointmentId, studentId, "", "", "", "", providerId, "",
            serviceType, appointmentDate, appointmentTime, reason, status);
   }
   public Appointment(int appointmentId, int studentId, String studentName, String studentSrCode,
                      int providerId, String providerName, String serviceType,
                      Date appointmentDate, Time appointmentTime, String reason, String status) {
       this(appointmentId, studentId, studentName, studentSrCode, "", "", providerId, providerName,
            serviceType, appointmentDate, appointmentTime, reason, status);
   }
   public Appointment(int appointmentId, int studentId, String studentName, String studentSrCode,
                      String walkInName, String walkInSrCode, int providerId, String providerName,
                      String serviceType, Date appointmentDate, Time appointmentTime,
                      String reason, String status) {
       this.appointmentId = appointmentId;
       this.studentId = studentId;
       this.studentName = studentName;
       this.studentSrCode = studentSrCode;
       this.walkInName = walkInName;
       this.walkInSrCode = walkInSrCode;
       this.providerId = providerId;
       this.providerName = providerName;
       this.serviceType = serviceType;
       this.appointmentDate = appointmentDate;
       this.appointmentTime = appointmentTime;
       this.reason = reason;
       this.status = status;
   }
   public int getAppointmentId() { return appointmentId; }
   public int getStudentId() { return studentId; }
   public String getStudentName() { return studentName; }
   public String getStudentSrCode() { return studentSrCode; }
   public String getWalkInName() { return walkInName; }
   public String getWalkInSrCode() { return walkInSrCode; }
   public int getProviderId() { return providerId; }
   public String getProviderName() { return providerName; }
   public String getServiceType() { return serviceType; }
   public Date getAppointmentDate() { return appointmentDate; }
   public Time getAppointmentTime() { return appointmentTime; }
   public String getReason() { return reason; }
   public String getStatus() { return status; }
   public String getDisplayStudentName() {
       if (studentName != null && !studentName.isBlank()) {
           return studentName;
       }
       return (walkInName != null && !walkInName.isBlank()) ? walkInName : "Walk-In Guest";
   }
   public String getDisplayStudentSrCode() {
       if (studentSrCode != null && !studentSrCode.isBlank()) {
           return studentSrCode;
       }
       return (walkInSrCode != null && !walkInSrCode.isBlank()) ? walkInSrCode : "N/A";
   }
}


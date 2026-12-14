package model;
import java.sql.Date;
import java.sql.Time;
import java.text.SimpleDateFormat;
public class ScheduleSlot {
   private final int scheduleId;
   private final int providerId;
   private final String providerName;
   private final Date availableDate;
   private final Time startTime;
   private final Time endTime;
   private final boolean available;
   public ScheduleSlot(int scheduleId, int providerId, String providerName,
                       Date availableDate, Time startTime, Time endTime, boolean available) {
       this.scheduleId = scheduleId;
       this.providerId = providerId;
       this.providerName = providerName;
       this.availableDate = availableDate;
       this.startTime = startTime;
       this.endTime = endTime;
       this.available = available;
   }
   public int getScheduleId() { return scheduleId; }
   public int getProviderId() { return providerId; }
   public String getProviderName() { return providerName; }
   public Date getAvailableDate() { return availableDate; }
   public Time getStartTime() { return startTime; }
   public Time getEndTime() { return endTime; }
   public boolean isAvailable() { return available; }
   public String getFormattedTimeRange() {
       if (startTime == null || endTime == null) {
           return "Fixed Daily Slots";
       }
       SimpleDateFormat fmt = new SimpleDateFormat("hh:mm a");
       return fmt.format(startTime) + " - " + fmt.format(endTime);
   }
   @Override
   public String toString() {
       return availableDate + " | " + getFormattedTimeRange() + " (" + providerName + ")";
   }
}


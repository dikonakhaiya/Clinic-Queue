package model;
import java.sql.Timestamp;
public class Announcement {
  private int announcementId;
  private String title;
  private String message;
  private int createdBy;
  private Timestamp datePosted;
  private boolean published;
  public Announcement(int announcementId, String title, String message,
                      int createdBy, Timestamp datePosted, boolean published) {
      this.announcementId = announcementId;
      this.title = title;
      this.message = message;
      this.createdBy = createdBy;
      this.datePosted = datePosted;
      this.published = published;
  }
  public int getAnnouncementId() { return announcementId; }
  public String getTitle() { return title; }
  public String getMessage() { return message; }
  public int getCreatedBy() { return createdBy; }
  public Timestamp getDatePosted() { return datePosted; }
  public boolean isPublished() { return published; }
}


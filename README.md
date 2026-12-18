# ClinicQueue

A desktop clinic appointment and daily patient queue management system built with **Java Swing** and **MySQL** for the **BatState-U Lipa Campus Clinic**.

---

## Project Overview

ClinicQueue addresses the need for an organized way to manage appointments and daily patient queues at the BatState-U Lipa Campus Clinic. Manual appointment recording can make it difficult to monitor available consultation times, identify booked patients, handle walk-ins, and communicate clinic announcements. The system centralizes student appointment requests, provider schedules, queue records, and clinic announcements in a MySQL database.

---

## Core System Modules

The system is organized around five (5) foundational operational modules:

1. **Role-Based Account Management:** Role-based access control and user authentication across Admin, Student, Dentist, and Doctor accounts, including student registration with `XX-XXXXX` SR-Code validation.
2. **Appointment Booking:** Streamlined booking of medical and dental appointments by service type, provider, date, and available 15-minute time slots with overlap prevention and daily booking limits.
3. **Admin Dashboard (Monitor & Create Appointments):** Centralized monitoring of appointment statuses, 15-minute provider schedule generation, date blocking, and walk-in triage entry for both registered students and walk-in guests.
4. **Clinic Announcement:** Creation, editing, publishing, and deletion of clinic advisories visible to students.
5. **Appointment Report:** Automated, chronological listing and status-filtered reporting of scheduled and walk-in appointments across admin and provider views.

---

## Key System Features

### 1. User Authentication & Role Management
* **User Login:** Supports Admin, Student, Dentist, and Doctor roles.
* **Student Registration:** Self-service sign-up with `XX-XXXXX` SR-Code format validation and duplicate checks.
* **Dashboard & Routing:** Role-specific views (`AdminDashboard`, `StudentDashboard`, `DentistDashboard`, `DoctorDashboard`).

### 2. Dashboard & Monitoring
* **Admin Dashboard Overview:**
  * **Status-Filtered Appointment Monitoring:** Filter records across `ALL`, `PENDING`, `CONFIRMED`, `COMPLETED`, `CANCELLED`, and `WALK_IN`.
  * **Bulk Selection & Cleanup:** Select All Completed, Select All Cancelled, Delete Completed, and Delete Cancelled records.
  * **Walk-In Triage Entry:** Add walk-in patients via Registered Student Selection or Manual Guest Entry.
* **Provider Daily Queue Overview:**
  * **Priority Queue Sorting:** Prioritizes `WALK_IN` patients at the top, followed by chronological date and time.
  * **Status Guardrails:** Blocks marking `PENDING` or `CANCELLED` appointments as `COMPLETED`.

### 3. Schedule & Record Maintenance
* **Schedule Maintenance:** Generate conflict-free 15-minute slots, block holiday/event dates, delete slots, and view availability (`Yes` / `No`).
* **Announcement Maintenance:** Create, Edit, Publish/Unpublish, and Delete clinic announcements.

### 4. Reporting Module
* **All Appointments Chronological Report:** Displays SR-Code, Student/Guest Name, Provider, Service, Date, Time, Reason, and Status.
* **Status-Filtered Appointment Report:** Generates appointment listings filtered by status.
* **Provider Daily Patient Queue Report:** Generates daily patient queue reports for Doctor and Dentist accounts.

---
## UI Walkthrough

### 1. Authentication Screens (`LoginFrame` and `RegisterFrame`)
* **Login:** Users enter their credentials and sign in through `UserManager`, which routes them to their role-specific dashboard.
* **Student Registration:** New students register with their full name, `XX-XXXXX` SR-Code, username, and password, with client-side validation before saving to `users`.

### 2. Student Dashboard (`StudentDashboard`)
* **Announcements:** Displays published notices loaded via `AnnouncementManager`.
* **Slot Booking:** Lets students choose a service/provider, date, and available time slot, then submits through `AppointmentManager` to lock the slot and create a `PENDING` booking.
* **Manage Bookings:** Shows the student's appointment list and supports cancelling eligible bookings while releasing the schedule slot.

### 3. Provider Queues (`DoctorDashboard` and `DentistDashboard`)
* **Daily Queue View:** Filters appointments by selected date (`YYYY-MM-DD`) via `AppointmentManager`.
* **Queue Updates:** Lets doctors and dentists mark eligible `CONFIRMED` or `WALK_IN` visits as `COMPLETED`.

### 4. Admin Console (`AdminDashboard`)
* **Appointments and Walk-Ins:** Supports status updates, cleanup by status, and logging `WALK_IN` records (with or without a linked student account).
* **Schedule Management:** Generates interval slots, blocks dates, and removes slots in `provider_schedules`.
* **Announcements and Users:** Publishes, edits, or deletes notices via `AnnouncementManager`, and manages accounts or batch removals via `UserManager`.

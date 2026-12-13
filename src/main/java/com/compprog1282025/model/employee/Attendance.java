package com.compprog1282025.model.employee;

import jakarta.persistence.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import com.compprog1282025.model.interfaces.TimeTrackable;

@Entity
@Table(name = "T_Attendance")
public class Attendance implements TimeTrackable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "attendance_id")
    private Long attendanceId;  // Changed to Long — BIGINT in your SQL

    @Column(name = "employee_number", nullable = false)
    private int employeeNumber;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate date;

    @Column(name = "time_in", nullable = false)
    private LocalTime timeIn;

    @Column(name = "time_out")
    private LocalTime timeOut;

    @Column(name = "status", length = 30)
    private String status;

    // Transient — fetched via JOIN in DAO, not stored in T_Attendance
    @Transient private String firstName;
    @Transient private String lastName;

    public Attendance() {}

    public Attendance(int employeeNumber, LocalDate date, LocalTime timeIn) {
        this.employeeNumber = employeeNumber;
        this.date = date;
        this.timeIn = timeIn;
    }

    @Override
    public double getHoursWorked() {
        if (timeIn == null || timeOut == null) return 0.0;
        return Duration.between(timeIn, timeOut).toSeconds() / 3600.0;
    }
    

    public Attendance(String ignoredId, int employeeNumber, String firstName,
                      String lastName, LocalDate date, LocalTime timeIn) {
        this.employeeNumber = employeeNumber;
        this.firstName = firstName;   // @Transient field
        this.lastName = lastName;     // @Transient field
        this.date = date;
        this.timeIn = timeIn;
    }

    // Getters & Setters
    public Long getAttendanceId() { return attendanceId; }
    public void setAttendanceId(Long attendanceId) { this.attendanceId = attendanceId; }
    public int getEmployeeNumber() { return employeeNumber; }
    public void setEmployeeNumber(int employeeNumber) { this.employeeNumber = employeeNumber; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getTimeIn() { return timeIn; }
    public void setTimeIn(LocalTime timeIn) { this.timeIn = timeIn; }
    public LocalTime getTimeOut() { return timeOut; }
    public void setTimeOut(LocalTime timeOut) { this.timeOut = timeOut; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getTimeInFormatted() {
        return timeIn != null ? timeIn.format(DateTimeFormatter.ofPattern("HH:mm")) : "--:--";
    }
    public String getTimeOutFormatted() {
        return timeOut != null ? timeOut.format(DateTimeFormatter.ofPattern("HH:mm")) : "--:--";
    }
}
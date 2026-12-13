package com.compprog1282025.model.employee;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "T_Requests")
public class Request {

    @Id
    @Column(name = "request_id", length = 20)
    private String requestId;

    @Column(name = "employee_number", nullable = false)
    private int employeeNumber;

    @Column(name = "request_type", nullable = false, length = 30)
    private String type;

    @Column(name = "category", nullable = false, length = 50)
    private String category;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "start_time", length = 10)
    private String startTime;

    @Column(name = "end_time", length = 10)
    private String endTime;

    @Column(name = "reason", nullable = false, length = 500)
    private String reason;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "date_filed", nullable = false)
    private LocalDate dateFiled;

    @Column(name = "approved_by_employee_number")
    private String approvedByEmployeeNo;

    @Transient  // full name is fetched via JOIN, not stored
    private String approvedByFullName;

    public Request() {}

    // all existing getters/setters stay exactly the same
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public int getEmployeeNumber() { return employeeNumber; }
    public void setEmployeeNumber(int employeeNumber) { this.employeeNumber = employeeNumber; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getDateFiled() { return dateFiled; }
    public void setDateFiled(LocalDate dateFiled) { this.dateFiled = dateFiled; }
    public String getApprovedByFullName() { return approvedByFullName; }
    public void setApprovedByFullName(String approvedByFullName) { this.approvedByFullName = approvedByFullName; }
    public String getApprovedByEmployeeNo() { return approvedByEmployeeNo; }
    public void setApprovedByEmployeeNo(String approvedByEmployeeNo) { this.approvedByEmployeeNo = approvedByEmployeeNo; }
}
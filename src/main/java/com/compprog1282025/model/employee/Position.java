// This is a Mini Data Container for Employees' position at MotorPH. This stores Job Title and department

package com.compprog1282025.model.employee;

import jakarta.persistence.*;

@Entity
@Table(name = "T_Positions")
public class Position {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "position_id")
    private Integer positionId;

    @Column(name = "job_title", nullable = false, length = 100)
    private String jobTitle;

    // ManyToOne
    @ManyToOne
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    public Position() {}

    public Position(String jobTitle, Department department) {
        this.jobTitle = jobTitle;
        this.department = department;
    }

    public Integer getPositionId() { return positionId; }
    public void setPositionId(Integer positionId) { this.positionId = positionId; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    @Override
    public String toString() { return jobTitle; }
}
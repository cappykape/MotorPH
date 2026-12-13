/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.compprog1282025.model.employee;

import jakarta.persistence.*;

@Entity
@Table(name = "T_Employee_Positions")
public class EmployeePosition {

    @Id
    @Column(name = "employee_number")
    private int employeeNumber;

    @ManyToOne
    @JoinColumn(name = "position_id", nullable = false)
    private Position position;

    public EmployeePosition() {}

    public EmployeePosition(int employeeNumber, Position position) {
        this.employeeNumber = employeeNumber;
        this.position = position;
    }

    public int getEmployeeNumber() { 
        return employeeNumber; 
    }
    
    public void setEmployeeNumber(int employeeNumber) {
        this.employeeNumber = employeeNumber; 
    }
    
    public Position getPosition() { 
        return position; 
    }
    
    public void setPosition(Position position) {
        this.position = position; 
    }

    // Convenience methods your Employee.java was already calling
    public String getJobTitle() {
        return position != null ? position.getJobTitle() : "No Position";
    }

    public String getDepartment() {
        return (position != null && position.getDepartment() != null)
                ? position.getDepartment().getDepartmentName()
                : "No Department";
    }
    
    // Add to EmployeePosition.java

public void setJobTitle(String jobTitle) {
    if (this.position == null) this.position = new Position(jobTitle, null);
    else this.position.setJobTitle(jobTitle);
}

public void setDepartment(String departmentName) {
    Department dept = new Department(departmentName);
    if (this.position == null) this.position = new Position(null, dept);
    else this.position.setDepartment(dept);
}


}
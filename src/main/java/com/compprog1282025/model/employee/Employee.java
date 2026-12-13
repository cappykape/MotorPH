package com.compprog1282025.model.employee;

import jakarta.persistence.*;
import java.time.LocalDate;
import com.compprog1282025.model.interfaces.Payable;
import com.compprog1282025.model.interfaces.Printable;

@Entity
@Table(name = "T_Employees")
public class Employee implements Printable, Payable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_number")
    private int employeeNumber;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "birthday", nullable = false)
    private LocalDate birthday;

    @Column(name = "employment_status", nullable = false, length = 50)
    private String status;

    @Column(name = "address", nullable = false, length = 255)
    private String address;

    @Column(name = "phone", nullable = false, length = 30)
    private String phone;

    @Column(name = "sss_number", unique = true, length = 20)
    private String sss;

    @Column(name = "philhealth_number", unique = true, length = 20)
    private String philHealth;

    @Column(name = "tin_number", unique = true, length = 20)
    private String tin;

    @Column(name = "pagibig_number", unique = true, length = 20)
    private String pagIbig;

    @Column(name = "archived", nullable = false)
    private boolean archived = false;

    // Self-referencing FK for supervisor
    @ManyToOne
    @JoinColumn(name = "supervisor_employee_number")
    private Employee supervisor;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "employee_number",
        referencedColumnName = "employee_number",
        insertable = false,
        updatable = false
    )
    private EmployeePosition employeePosition;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "employee_number",
        referencedColumnName = "employee_number",
        insertable = false,
        updatable = false
    )
    private Compensation salary;

    // Required by Hibernate
    public Employee() {}

    public Employee(int employeeNumber, String firstName, String lastName, LocalDate birthday,
                    ContactInfo contact, GovernmentID govId, Position position,
                    Compensation salary, String status, String supervisorName) {
        this.employeeNumber = employeeNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthday = birthday;
        this.status = status;
        this.salary = salary;
        if(position != null){
            setPosition(position);
        }
        if (contact != null) {
            this.address = contact.getAddress();
            this.phone = contact.getPhone();
        }
        if (govId != null) {
            this.sss = govId.getSss();
            this.philHealth = govId.getPhilHealth();
            this.tin = govId.getTin();
            this.pagIbig = govId.getPagIbig();
        }
    }

    // Getters & Setters
    @Override
    public int getEmployeeNumber() { return employeeNumber; }
    public void setEmployeeNumber(int employeeNumber) { this.employeeNumber = employeeNumber; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public LocalDate getBirthday() { return birthday; }
    public void setBirthday(LocalDate birthday) { this.birthday = birthday; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getSss() { return sss; }
    public void setSss(String sss) { this.sss = sss; }
    public String getPhilHealth() { return philHealth; }
    public void setPhilHealth(String philHealth) { this.philHealth = philHealth; }
    public String getTin() { return tin; }
    public void setTin(String tin) { this.tin = tin; }
    public String getPagIbig() { return pagIbig; }
    public void setPagIbig(String pagIbig) { this.pagIbig = pagIbig; }
    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }
    public Employee getSupervisor() { return supervisor; }
    public void setSupervisor(Employee supervisor) { this.supervisor = supervisor; }

    public EmployeePosition getPosition() {
        return employeePosition;
    }
    
    public Compensation getSalary() { return salary; }
    public void setSalary(Compensation salary) { this.salary = salary; }

    public String getFullName() {
        return String.format("%s, %s", lastName, firstName);
    }

    @Override
    public double getBasicSalary() {
        return salary == null ? 0.0 : salary.getBasicSalary();
    }

    @Override
    public String toString() {
        return String.format("[%d] %s %s | %s", employeeNumber, firstName, lastName, status);
    }
    

    // ContactInfo compatibility 

    public ContactInfo getContact() {
        return new ContactInfo(this.address, this.phone);
    }

    public void setContact(ContactInfo contact) {
        if (contact != null) {
            this.address = contact.getAddress();
            this.phone = contact.getPhone();
        }
    }


    public GovernmentID getGovernmentID() {
        return new GovernmentID(this.sss, this.philHealth, this.tin, this.pagIbig);
    }

    public void setGovernmentID(GovernmentID govId) {
        if (govId != null) {
            this.sss = govId.getSss();
            this.philHealth = govId.getPhilHealth();
            this.tin = govId.getTin();
            this.pagIbig = govId.getPagIbig();
        }
    }

    // Supervisor compatibility

    public String getSupervisorName() {
        return supervisor != null ? supervisor.getFullName() : "None";
    }

    public void setSupervisorName(String supervisorName) {
        // supervisorName is stored via the supervisor Employee reference
    }
    
    public void setPosition(Position position) {
    if (this.employeePosition == null) {
        this.employeePosition = new EmployeePosition();
    }
    this.employeePosition.setPosition(position);
}
}
package com.compprog1282025.model.user;

import com.compprog1282025.model.employee.Employee;
import com.compprog1282025.model.interfaces.Authenticatable;
import com.compprog1282025.model.interfaces.Printable;
import jakarta.persistence.*;

@Entity
@Table(name = "T_Users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role", discriminatorType = DiscriminatorType.STRING)
public abstract class User implements Printable, Authenticatable {

    @Id
    @Column(name = "employee_number")
    private int employeeNumber;

    @Column(name = "username", nullable = false, unique = true, length = 100)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    // 'role' is handled by @DiscriminatorColumn above — don't map it separately
    @Transient
    private Role role;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    // Not stored in T_Users — fetched separately via EmployeeDAO
    @Transient
    private Employee employee;

    // Required by Hibernate
    public User() {}

    public User(String username, String passwordHash, int employeeNumber, Role role, boolean enabled) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.employeeNumber = employeeNumber;
        this.role = role;
        this.enabled = enabled;
    }

    // getters/setters stay exactly the same as before...
    public Role getRole() { return role; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public int getEmployeeNumber() { return employeeNumber; }
    public void setEmployeeNumber(int employeeNumber) { this.employeeNumber = employeeNumber; }
    public Employee getEmployee() { return this.employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override
    public boolean authenticate(String rawPassword) {
        if (rawPassword == null || passwordHash == null || passwordHash.isBlank()) return false;
        return org.mindrot.jbcrypt.BCrypt.checkpw(rawPassword, passwordHash);
    }

    @Override
    public abstract String toString();
}
package com.compprog1282025.model.employee;
import jakarta.persistence.*;

@Entity
@Table(name = "T_Employee_Compensation")

// This is a Mini Data Container for Employees' salary and allowances

// Money logic in here!

public class Compensation{
    @Id
    @Column(name = "employee_number")
    private int employeeNumber;

    @Column(name = "basic_salary", nullable = false)
    private double basicSalary;

    @Column(name = "rice_subsidy", nullable = false)
    private double riceSubsidy;

    @Column(name = "phone_allowance", nullable = false)
    private double phoneAllowance;

    @Column(name = "clothing_allowance", nullable = false)
    private double clothingAllowance;

    // Required by Hibernate
    public Compensation() {}

    // main constructor to initialize all fields
    public Compensation(double basicSalary, double riceSubsidy, double phoneAllowance, double clothingAllowance) {
        this.basicSalary = basicSalary;
        this.riceSubsidy = riceSubsidy;
        this.phoneAllowance = phoneAllowance;
        this.clothingAllowance = clothingAllowance;
    }


    // overload constructor
    public Compensation(double basicSalary) {
    	this.basicSalary = basicSalary;
    	this.riceSubsidy = 1500;
    	if (basicSalary >= 60000) {
    		this.phoneAllowance = 2000;
    		this.clothingAllowance = 1000;
    	} else if (basicSalary >= 50000) {
    		this.phoneAllowance = 1000;
    		this.clothingAllowance = 1000;
    	} else if (basicSalary >= 40000) {
    		this.phoneAllowance = 800;
    		this.clothingAllowance = 800;
    	} else {
    		this.phoneAllowance = 500;
    		this.clothingAllowance = 500;
    	}
    }
    
    // Getters and Setters - allow access and modification of the compensation fields for an employee
    public double getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(double basicSalary) {
        this.basicSalary = basicSalary;
    }

    public double getRiceSubsidy() {
        return riceSubsidy;
    }

    public void setRiceSubsidy(double riceSubsidy) {
        this.riceSubsidy = riceSubsidy;
    }

    public double getPhoneAllowance() {
        return phoneAllowance;
    }

    public void setPhoneAllowance(double phoneAllowance) {
        this.phoneAllowance = phoneAllowance;
    }

    public double getClothingAllowance() {
        return clothingAllowance;
    }

    public void setClothingAllowance(double clothingAllowance) {
        this.clothingAllowance = clothingAllowance;
    }
    
    public double calculateHourlyRate() {
    	return basicSalary/21/8;
    }
    
    public double calculateGrossSemiRate() {
    	return basicSalary/2;
    }

// Formatting to show currency style

    // @Override WILL COME BACK TO THIS LATER
    // public String toString() {

    //     // This is an action of this class, it calculates locally just for display
    //     double totalBenefits = riceSubsidy + phoneAllowance + clothingAllowance;

    //     return String.format("Basic: %.2f | Total Benefits: %.2f", basicSalary, getTotalBenefits());
    // }

}

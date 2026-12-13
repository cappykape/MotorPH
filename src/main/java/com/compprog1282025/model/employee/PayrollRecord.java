package com.compprog1282025.model.employee;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "T_Payroll_Records")
public class PayrollRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payroll_record_id")
    private Long payrollRecordId;

    @Column(name = "employee_number", nullable = false)
    private int employeeNumber;

    @Column(name = "payroll_year", nullable = false)
    private int payrollYear;

    @Column(name = "payroll_month", nullable = false)
    private int payrollMonth;

    @Column(name = "basic_salary", nullable = false)
    private double basicSalary;

    @Column(name = "rice_subsidy", nullable = false)
    private double riceSubsidy;

    @Column(name = "phone_allowance", nullable = false)
    private double phoneAllowance;

    @Column(name = "clothing_allowance", nullable = false)
    private double clothingAllowance;

    @Column(name = "gross_pay", nullable = false)
    private double grossPay;

    @Column(name = "sss", nullable = false)
    private double sss;

    @Column(name = "philhealth", nullable = false)
    private double philhealth;

    @Column(name = "pagibig", nullable = false)
    private double pagibig;

    @Column(name = "withholding_tax", nullable = false)
    private double withholdingTax;

    @Column(name = "total_deductions", nullable = false)
    private double totalDeductions;

    @Column(name = "net_pay", nullable = false)
    private double netPay;

    @Column(name = "processed_by_employee_number")
    private Integer processedByEmployeeNumber;

    @Column(name = "processed_at", nullable = false)
    private LocalDateTime processedAt;

    @Column(name = "pdf_path", length = 255)
    private String pdfPath;

    public PayrollRecord() {}

    // Getters & Setters
    public Long getPayrollRecordId() { return payrollRecordId; }
    public int getEmployeeNumber() { return employeeNumber; }
    public void setEmployeeNumber(int employeeNumber) { this.employeeNumber = employeeNumber; }
    public int getPayrollYear() { return payrollYear; }
    public void setPayrollYear(int payrollYear) { this.payrollYear = payrollYear; }
    public int getPayrollMonth() { return payrollMonth; }
    public void setPayrollMonth(int payrollMonth) { this.payrollMonth = payrollMonth; }
    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }
    public double getRiceSubsidy() { return riceSubsidy; }
    public void setRiceSubsidy(double riceSubsidy) { this.riceSubsidy = riceSubsidy; }
    public double getPhoneAllowance() { return phoneAllowance; }
    public void setPhoneAllowance(double phoneAllowance) { this.phoneAllowance = phoneAllowance; }
    public double getClothingAllowance() { return clothingAllowance; }
    public void setClothingAllowance(double clothingAllowance) { this.clothingAllowance = clothingAllowance; }
    public double getGrossPay() { return grossPay; }
    public void setGrossPay(double grossPay) { this.grossPay = grossPay; }
    public double getSss() { return sss; }
    public void setSss(double sss) { this.sss = sss; }
    public double getPhilhealth() { return philhealth; }
    public void setPhilhealth(double philhealth) { this.philhealth = philhealth; }
    public double getPagibig() { return pagibig; }
    public void setPagibig(double pagibig) { this.pagibig = pagibig; }
    public double getWithholdingTax() { return withholdingTax; }
    public void setWithholdingTax(double withholdingTax) { this.withholdingTax = withholdingTax; }
    public double getTotalDeductions() { return totalDeductions; }
    public void setTotalDeductions(double totalDeductions) { this.totalDeductions = totalDeductions; }
    public double getNetPay() { return netPay; }
    public void setNetPay(double netPay) { this.netPay = netPay; }
    public Integer getProcessedByEmployeeNumber() { return processedByEmployeeNumber; }
    public void setProcessedByEmployeeNumber(Integer n) { this.processedByEmployeeNumber = n; }
    public LocalDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }
    public String getPdfPath() { return pdfPath; }
    public void setPdfPath(String pdfPath) { this.pdfPath = pdfPath; }
}
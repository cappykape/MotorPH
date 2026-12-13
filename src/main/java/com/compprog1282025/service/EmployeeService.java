package com.compprog1282025.service;

import com.compprog1282025.dao.AttendanceDAO;
import com.compprog1282025.dao.EmployeeDAO;
import com.compprog1282025.dao.RequestDAO;
import com.compprog1282025.dao.UserDAO;
import com.compprog1282025.model.employee.Employee;
import com.compprog1282025.model.user.Session;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class EmployeeService {
    private static final int FIRST_EMPLOYEE_NUMBER = 10001;
    private static final Path EMPLOYEE_ID_SEQUENCE_PATH = Path.of("data", "employee_id_sequence.txt");

    private final EmployeeDAO employeeDao;
    private final AttendanceDAO attendanceDao;
    private final RequestDAO requestDao;
    private final UserDAO userDao;

    public EmployeeService(EmployeeDAO employeeDao) {
        this(employeeDao, new AttendanceDAO(), new RequestDAO(), new UserDAO());
    }

    public EmployeeService(EmployeeDAO employeeDao, AttendanceDAO attendanceDao, RequestDAO requestDao, UserDAO userDao) {
        this.employeeDao = employeeDao;
        this.attendanceDao = attendanceDao;
        this.requestDao = requestDao;
        this.userDao = userDao;
    }

    public Employee getEmployee(int employeeNumber) {
        return employeeDao.findById(employeeNumber);
    }

    public Employee getEmployeeDetails(int employeeNumber) {
        return employeeDao.findById(employeeNumber);
    }

    public List<Employee> getEmployeeDirectory(Session session) throws InvalidAccessException {
        AccessControlService.requireEmployeeManagement(session, "Employee directory access");
        return new ArrayList<>(employeeDao.getAll());
    }

    public List<Employee> searchEmployees(String query, Session session) throws InvalidAccessException {
        if (!AccessControlService.canViewEmployeeDirectory(session)) {
            AccessControlService.deny("Employee search", "HR, FINANCE, or ADMIN");
        }
        String normalizedQuery = normalizeSearchQuery(query);
        if (normalizedQuery.isEmpty()) {
            return employeeDao.getAll().stream()
                    .sorted(Comparator.comparingInt(Employee::getEmployeeNumber))
                    .toList();
        }

        return employeeDao.getAll().stream()
                .filter(employee -> matchesSearch(employee, normalizedQuery))
                .sorted(Comparator.comparingInt(Employee::getEmployeeNumber))
                .toList();
    }

    public List<Employee> getArchivedEmployees(Session session) throws InvalidAccessException {
        AccessControlService.requireEmployeeDelete(session, "View archived employees");
        return employeeDao.getArchivedEmployees().stream()
                .sorted(Comparator.comparingInt(Employee::getEmployeeNumber))
                .toList();
    }

    public void addEmployee(Employee employee, Session session) throws InvalidAccessException {
        AccessControlService.requireEmployeeManagement(session, "Create employee");
        validateEmployeeData(employee);
        ensureUniqueEmployeeNumber(employee.getEmployeeNumber());
        employeeDao.insert(employee);
        persistNextEmployeeNumber(employee.getEmployeeNumber() + 1);
    }

    public void createEmployee(Employee employee, Session session) throws InvalidAccessException {
        addEmployee(employee, session);
    }

    public void updateEmployee(Employee employee, Session session) throws InvalidAccessException {
        updateEmployee(employee.getEmployeeNumber(), employee, session);
    }

    public void updateEmployee(int originalEmployeeNumber, Employee employee, Session session) throws InvalidAccessException {
        AccessControlService.requireEmployeeManagement(session, "Update employee");
        validateEmployeeData(employee);
        ensureEmployeeExists(originalEmployeeNumber);
        ensureUniqueEmployeeNumberForUpdate(originalEmployeeNumber, employee.getEmployeeNumber());
        employeeDao.updateByEmployeeNumber(originalEmployeeNumber, employee);
    }

    public void archiveEmployee(int employeeNumber, Session session) throws InvalidAccessException {
        AccessControlService.requireEmployeeManagement(session, "Archive employee");

        Employee employee = employeeDao.findById(employeeNumber);
        if (employee == null) {
            throw new IllegalArgumentException("Employee not found: " + employeeNumber);
        }

        employeeDao.archive(employeeNumber);
    }

    public void restoreArchivedEmployee(int employeeNumber, Session session) throws InvalidAccessException {
        AccessControlService.requireEmployeeDelete(session, "Restore archived employee");
        if (employeeDao.findById(employeeNumber) != null) {
            throw new IllegalArgumentException("Employee already exists in active records: " + employeeNumber);
        }
        if (employeeDao.findArchivedById(employeeNumber) == null) {
            throw new IllegalArgumentException("Archived employee not found: " + employeeNumber);
        }
        employeeDao.restoreArchivedEmployee(employeeNumber);
    }

    public void removeEmployee(int employeeNumber, Session session) throws InvalidAccessException {
        AccessControlService.requireEmployeeDelete(session, "Delete employee");
        ensureEmployeeExists(employeeNumber);

        employeeDao.delete(employeeNumber);
        attendanceDao.deleteByEmployeeNumber(employeeNumber);
        requestDao.deleteByEmployeeNumber(employeeNumber);
        userDao.delete(employeeNumber);
    }

    public List<Employee> getAllEmployees(Session session) throws InvalidAccessException {
        if (!AccessControlService.canViewEmployeeDirectory(session)) {
            AccessControlService.deny("Employee directory access", "HR, FINANCE, or ADMIN");
        }
        return employeeDao.getAll();
    }

    public int getNewId() {
        int persistedNextEmployeeNumber = readPersistedNextEmployeeNumber();
        int derivedNextEmployeeNumber = findHighestActiveEmployeeNumber() + 1;
        int nextEmployeeNumber = Math.max(derivedNextEmployeeNumber, persistedNextEmployeeNumber);
        persistNextEmployeeNumber(nextEmployeeNumber);
        return nextEmployeeNumber;
    }

    public void validateEmployeeData(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee payload is required.");
        }
        if (employee.getEmployeeNumber() <= 0) {
            throw new IllegalArgumentException("Invalid input: Employee Number must be numeric and greater than zero.");
        }

        employee.setFirstName(InputValidationService.requirePersonName("First Name", employee.getFirstName()));
        employee.setLastName(InputValidationService.requirePersonName("Last Name", employee.getLastName()));

        if (employee.getBirthday() == null) {
            throw new IllegalArgumentException("Invalid input: Birthday is required.");
        }
        validateBirthday(employee.getBirthday());

        if (employee.getContact() == null) {
            throw new IllegalArgumentException("Invalid input: Contact information is required.");
        }
        employee.getContact().setAddress(InputValidationService.requireAddress(employee.getContact().getAddress()));
        employee.getContact().setPhone(InputValidationService.requirePhoneNumber(employee.getContact().getPhone()));

        if (employee.getGovernmentID() == null) {
            throw new IllegalArgumentException("Invalid input: Government IDs are required.");
        }
        employee.getGovernmentID().setSss(InputValidationService.requireSssNumber(employee.getGovernmentID().getSss()));
        employee.getGovernmentID().setPhilHealth(InputValidationService.requirePhilHealthNumber(employee.getGovernmentID().getPhilHealth()));
        employee.getGovernmentID().setTin(InputValidationService.requireTinNumber(employee.getGovernmentID().getTin()));
        employee.getGovernmentID().setPagIbig(InputValidationService.requirePagIbigNumber(employee.getGovernmentID().getPagIbig()));

        if (employee.getPosition() == null 
            || employee.getPosition().getPosition() == null
            || employee.getPosition().getJobTitle() == null 
            || employee.getPosition().getJobTitle().isBlank()
            || employee.getPosition().getDepartment() == null 
            || employee.getPosition().getDepartment().isBlank())
            {
            throw new IllegalArgumentException("Invalid input: Position and department are required.");
        }
        employee.getPosition().setJobTitle(InputValidationService.requirePositionTitle(employee.getPosition().getJobTitle()));
        employee.getPosition().setDepartment(InputValidationService.requireLabel("Department", employee.getPosition().getDepartment()));

        if (employee.getSalary() == null) {
            throw new IllegalArgumentException("Invalid input: Salary information is required.");
        }
        InputValidationService.requireNonNegative("Basic Salary", employee.getSalary().getBasicSalary());
        InputValidationService.requireNonNegative("Rice Subsidy", employee.getSalary().getRiceSubsidy());
        InputValidationService.requireNonNegative("Phone Allowance", employee.getSalary().getPhoneAllowance());
        InputValidationService.requireNonNegative("Clothing Allowance", employee.getSalary().getClothingAllowance());

        employee.setStatus(InputValidationService.requireLabel("Status", employee.getStatus()));
        employee.setSupervisorName(InputValidationService.requireLabel("Supervisor Name", employee.getSupervisorName()));
    }

    private void validateBirthday(LocalDate birthday) {
        LocalDate today = LocalDate.now();
        if (birthday.isAfter(today)) {
            throw new IllegalArgumentException("Invalid input: Birthday cannot be a future date.");
        }

        int age = Period.between(birthday, today).getYears();
        int minimumAge = ValidationConfig.minEmploymentAge();
        if (age < minimumAge) {
            throw new IllegalArgumentException("Invalid input: Employee must be at least " + minimumAge + " years old.");
        }
    }

    private void ensureUniqueEmployeeNumber(int employeeNumber) {
        if (employeeDao.findById(employeeNumber) != null) {
            throw new IllegalArgumentException("Employee Number already exists!");
        }
    }

    private void ensureUniqueEmployeeNumberForUpdate(int originalEmployeeNumber, int updatedEmployeeNumber) {
        Employee existing = employeeDao.findById(updatedEmployeeNumber);
        if (existing != null && originalEmployeeNumber != updatedEmployeeNumber) {
            throw new IllegalArgumentException("Employee Number already exists!");
        }
    }

    private void ensureEmployeeExists(int employeeNumber) {
        if (employeeDao.findById(employeeNumber) == null) {
            throw new IllegalArgumentException("Employee not found: " + employeeNumber);
        }
    }

    private boolean matchesSearch(Employee employee, String normalizedQuery) {
        String employeeNumber = String.valueOf(employee.getEmployeeNumber());
        if (employeeNumber.startsWith(normalizedQuery)) {
            return true;
        }

        String firstName = safeLower(employee.getFirstName());
        String lastName = safeLower(employee.getLastName());
        String fullName = (firstName + " " + lastName).trim();
        String reverseName = (lastName + ", " + firstName).trim();

        return firstName.contains(normalizedQuery)
                || lastName.contains(normalizedQuery)
                || fullName.contains(normalizedQuery)
                || reverseName.contains(normalizedQuery);
    }

    private String normalizeSearchQuery(String query) {
        return query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
    }

    private String safeLower(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private int findHighestActiveEmployeeNumber() {
        return employeeDao.getAll().stream()
                .mapToInt(Employee::getEmployeeNumber)
                .max()
                .orElse(FIRST_EMPLOYEE_NUMBER - 1);
    }

    private int readPersistedNextEmployeeNumber() {
        if (!Files.exists(EMPLOYEE_ID_SEQUENCE_PATH)) {
            return findHighestActiveEmployeeNumber() + 1;
        }

        try {
            String rawValue = Files.readString(EMPLOYEE_ID_SEQUENCE_PATH).trim();
            if (rawValue.isEmpty()) {
                return findHighestActiveEmployeeNumber() + 1;
            }
            return Integer.parseInt(rawValue);
        } catch (IOException | NumberFormatException exception) {
            return findHighestActiveEmployeeNumber() + 1;
        }
    }

    private void persistNextEmployeeNumber(int nextEmployeeNumber) {
        try {
            Files.writeString(EMPLOYEE_ID_SEQUENCE_PATH, String.valueOf(nextEmployeeNumber));
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to persist next employee number.", exception);
        }
    }
}

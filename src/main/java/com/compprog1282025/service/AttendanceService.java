package com.compprog1282025.service;

import com.compprog1282025.dao.AttendanceDAO;
import com.compprog1282025.model.employee.Attendance;
import com.compprog1282025.model.employee.AttendanceSummary;
import com.compprog1282025.model.employee.Employee;
import com.compprog1282025.model.user.Session;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class AttendanceService {
    private static final int MAX_SESSIONS_PER_DAY = 2;

    private final AttendanceDAO attendanceDao;
    private LocalDate minAttendanceDate;
    private LocalDate maxAttendanceDate;

    public AttendanceService(AttendanceDAO attendanceDao) {
        this.attendanceDao = attendanceDao;
        refreshDateRange();
    }

    private void refreshDateRange() {
        List<Attendance> attendanceList = attendanceDao.getAll();
        if (attendanceList != null && !attendanceList.isEmpty()) {
            this.minAttendanceDate = attendanceList.stream()
                    .map(Attendance::getDate)
                    .filter(java.util.Objects::nonNull)
                    .min(LocalDate::compareTo)
                    .orElse(LocalDate.now());

            this.maxAttendanceDate = attendanceList.stream()
                    .map(Attendance::getDate)
                    .filter(java.util.Objects::nonNull)
                    .max(LocalDate::compareTo)
                    .orElse(LocalDate.now());
        } else {
            this.minAttendanceDate = LocalDate.MIN;
            this.maxAttendanceDate = LocalDate.MAX;
        }
    }

    public boolean isWithinAttendanceRange(LocalDate date) {
        return !(date.isBefore(minAttendanceDate) || date.isAfter(maxAttendanceDate));
    }

    public boolean isWithinAttendanceRange(YearMonth month) {
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        return !(end.isBefore(minAttendanceDate) || start.isAfter(maxAttendanceDate));
    }

    public double calculateMonthlyHours(int employeeNumber, YearMonth month) {
        List<Attendance> attendanceList = attendanceDao.getAll();
        return attendanceList.stream()
                .filter(a -> a.getEmployeeNumber() == employeeNumber)
                .filter(a -> YearMonth.from(a.getDate()).equals(month))
                .mapToDouble(this::computeHours)
                .sum();
    }

    private double computeHours(Attendance attendance) {
        if (!isCompletedSession(attendance)) {
            return 0.0;
        }
        Duration duration = Duration.between(attendance.getTimeIn(), attendance.getTimeOut());
        return duration.isNegative() ? 0.0 : duration.toMinutes() / 60.0;
    }

    public void timeInAttendance(Session session, Employee employee) {
        if (session == null || session.getUser() == null || employee == null) {
            throw new IllegalStateException("No active employee session found.");
        }

        LocalDate today = LocalDate.now();
        Attendance openSession = findOpenSessionForDate(employee.getEmployeeNumber(), today);
        if (openSession != null) {
            session.setAttendance(openSession);
            throw new IllegalStateException("You already have an active attendance session for today.");
        }

        int completedSessions = countCompletedSessionsForDate(employee.getEmployeeNumber(), today);
        if (completedSessions >= MAX_SESSIONS_PER_DAY) {
            throw new IllegalStateException("You have already reached the maximum of 2 attendance sessions for today.");
        }

        LocalTime now = LocalTime.now();
        Attendance newRecord = new Attendance(
                buildAttendanceId(employee.getEmployeeNumber(), today, now),
                employee.getEmployeeNumber(),
                employee.getFirstName(),
                employee.getLastName(),
                today,
                now
        );

        LocalTime shiftStart = LocalTime.of(8, 0);
        newRecord.setStatus(now.isAfter(shiftStart) ? "Late" : "On Time");

        attendanceDao.insert(newRecord);
        session.setAttendance(newRecord);
        refreshDateRange();
    }

    public void timeOutAttendance(Session session, Employee employee) {
        if (session == null || session.getUser() == null || employee == null) {
            throw new IllegalStateException("No active employee session found.");
        }

        Attendance attendance = resolveOpenSession(session, employee.getEmployeeNumber(), LocalDate.now());
        if (attendance == null) {
            throw new IllegalStateException("No active attendance record found to Time Out.");
        }

        attendance.setTimeOut(LocalTime.now());
        attendanceDao.update(attendance);
        session.setAttendance(null);
    }

    public AttendanceSummary getMonthlySummary(int empId, int month, int year) {
        List<Attendance> allRecords = getAllRecordsForEmployee(empId);
        double total = 0;

        for (Attendance attendance : allRecords) {
            if (attendance.getDate().getMonthValue() == month && attendance.getDate().getYear() == year) {
                total += attendance.getHoursWorked();
            }
        }
        return new AttendanceSummary(total);
    }

    public List<Attendance> getMonthlyRecords(int employeeNum, int month, int year) {
        return attendanceDao.getAll().stream()
                .filter(a -> a.getEmployeeNumber() == employeeNum)
                .filter(a -> a.getDate().getMonthValue() == month)
                .filter(a -> a.getDate().getYear() == year)
                .collect(Collectors.toList());
    }

    public List<Attendance> getAllRecordsForEmployee(int employeeNumber) {
        return attendanceDao.getAll().stream()
                .filter(a -> a.getEmployeeNumber() == employeeNumber)
                .sorted(Comparator.comparing(Attendance::getDate).thenComparing(Attendance::getTimeIn))
                .collect(Collectors.toList());
    }

    public List<Attendance> getTeamAttendance(int month, int year, Session session) throws InvalidAccessException {
        if (!AccessControlService.canAccessHrPanel(session)) {
            AccessControlService.deny("View team attendance", "HR or ADMIN");
        }

        return attendanceDao.findByMonthWithNames(year, month);
    }

    public List<Attendance> getEmployeeAttendanceHistory(int employeeNumber, LocalDate fromDate, LocalDate toDate, Session session) throws InvalidAccessException {
        AccessControlService.requireAttendanceHistoryAccess(session, employeeNumber, "View employee attendance history");

        return attendanceDao.getAll().stream()
                .filter(a -> a.getEmployeeNumber() == employeeNumber)
                .filter(a -> fromDate == null || !a.getDate().isBefore(fromDate))
                .filter(a -> toDate == null || !a.getDate().isAfter(toDate))
                .sorted(Comparator.comparing(Attendance::getDate).reversed().thenComparing(Attendance::getTimeIn, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    private Attendance resolveOpenSession(Session session, int employeeNumber, LocalDate date) {
        Attendance currentSessionAttendance = session.getAttendance();
        if (isOpenSessionForDate(currentSessionAttendance, employeeNumber, date)) {
            return currentSessionAttendance;
        }

        Attendance persistedOpenSession = findOpenSessionForDate(employeeNumber, date);
        if (persistedOpenSession != null) {
            session.setAttendance(persistedOpenSession);
        }
        return persistedOpenSession;
    }

    private Attendance findOpenSessionForDate(int employeeNumber, LocalDate date) {
        return attendanceDao.getAll().stream()
                .filter(attendance -> attendance.getEmployeeNumber() == employeeNumber)
                .filter(attendance -> date.equals(attendance.getDate()))
                .filter(this::isOpenSession)
                .sorted(Comparator.comparing(Attendance::getTimeIn, Comparator.nullsLast(Comparator.reverseOrder())))
                .findFirst()
                .orElse(null);
    }

    private int countCompletedSessionsForDate(int employeeNumber, LocalDate date) {
        return (int) attendanceDao.getAll().stream()
                .filter(attendance -> attendance.getEmployeeNumber() == employeeNumber)
                .filter(attendance -> date.equals(attendance.getDate()))
                .filter(this::isCompletedSession)
                .count();
    }

    private boolean isCompletedSession(Attendance attendance) {
        return attendance != null && attendance.getTimeIn() != null && attendance.getTimeOut() != null;
    }

    private boolean isOpenSession(Attendance attendance) {
        return attendance != null && attendance.getTimeIn() != null && attendance.getTimeOut() == null;
    }

    private boolean isOpenSessionForDate(Attendance attendance, int employeeNumber, LocalDate date) {
        return isOpenSession(attendance)
                && attendance.getEmployeeNumber() == employeeNumber
                && date.equals(attendance.getDate());
    }

    private String buildAttendanceId(int employeeNumber, LocalDate date, LocalTime timeIn) {
        return String.format(
                "%d_%s_%s",
                employeeNumber,
                date,
                timeIn.format(DateTimeFormatter.ofPattern("HHmmssSSS"))
        );
    }
}

package com.compprog1282025.dao;

import com.compprog1282025.model.employee.Attendance;
import com.compprog1282025.util.HibernateUtility;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AttendanceDAO implements DAO<Attendance, Long> {

    @Override
    public void insert(Attendance attendance) {
        Transaction tx = null;
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(attendance);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void update(Attendance attendance) {
        Transaction tx = null;
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(attendance);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Long attendanceId) {
        Transaction tx = null;
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Attendance att = session.get(Attendance.class, attendanceId);
            if (att != null) session.remove(att);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public void deleteByEmployeeNumber(int employeeNumber) {
        Transaction tx = null;
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.createMutationQuery(
                "DELETE FROM Attendance WHERE employeeNumber = :empNum"
            ).setParameter("empNum", employeeNumber).executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public Attendance findById(Long attendanceId) {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            return session.get(Attendance.class, attendanceId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Attendance> getAll() {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            return session.createQuery("FROM Attendance", Attendance.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<Attendance> findByEmployeeNumber(int employeeNumber) {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            return session.createQuery(
                "FROM Attendance WHERE employeeNumber = :empNum ORDER BY date DESC",
                Attendance.class
            ).setParameter("empNum", employeeNumber).list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<Attendance> findByDateRange(int employeeNumber, LocalDate from, LocalDate to) {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            Query<Attendance> query = session.createQuery(
                "FROM Attendance WHERE employeeNumber = :empNum " +
                "AND date BETWEEN :from AND :to ORDER BY date ASC",
                Attendance.class
            );
            query.setParameter("empNum", employeeNumber);
            query.setParameter("from", from);
            query.setParameter("to", to);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    // Replaces old filterById(fullName) — now we search by employee number
    // since names are in T_Employees, not T_Attendance
    public List<Attendance> findByMonth(int employeeNumber, int year, int month) {
        LocalDate from = LocalDate.of(year, month, 1);
        LocalDate to = from.withDayOfMonth(from.lengthOfMonth());
        return findByDateRange(employeeNumber, from, to);
    }
    
    public List<Attendance> getAllWithNames() {
    try (Session session = HibernateUtility.getSessionFactory().openSession()) {
        List<Object[]> rows = session.createNativeQuery(
            "SELECT a.attendance_id, a.employee_number, e.first_name, e.last_name, " +
            "a.attendance_date, a.time_in, a.time_out, a.status " +
            "FROM T_Attendance a " +
            "JOIN T_Employees e ON a.employee_number = e.employee_number " +
            "ORDER BY a.attendance_date DESC"
        ).list();

        List<Attendance> result = new java.util.ArrayList<>();
        for (Object[] row : rows) {
            Attendance att = new Attendance();
            att.setAttendanceId(((Number) row[0]).longValue());
            att.setEmployeeNumber(((Number) row[1]).intValue());
            att.setFirstName((String) row[2]);
            att.setLastName((String) row[3]);
            att.setAttendanceId(((Number) row[0]).longValue());
            att.setEmployeeNumber(((Number) row[1]).intValue());
            att.setFirstName((String) row[2]);
            att.setLastName((String) row[3]);

            att.setDate((LocalDate) row[4]);
            att.setTimeIn((LocalTime) row[5]);
            att.setTimeOut(
                row[6] != null
                    ? (LocalTime) row[6]
                    : null
            );

            att.setStatus((String) row[7]);
            att.setStatus((String) row[7]);
            result.add(att);
        }
        return result;
    } catch (Exception e) {
        e.printStackTrace();
        return List.of();
    }
}

    // Also need this variant for month filtering with names
    public List<Attendance> findByMonthWithNames(int year, int month) {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            List<Object[]> rows = session.createNativeQuery(
                "SELECT a.attendance_id, a.employee_number, e.first_name, e.last_name, " +
                "a.attendance_date, a.time_in, a.time_out, a.status " +
                "FROM T_Attendance a " +
                "JOIN T_Employees e ON a.employee_number = e.employee_number " +
                "WHERE YEAR(a.attendance_date) = :year AND MONTH(a.attendance_date) = :month " +
                "ORDER BY a.attendance_date DESC, e.last_name ASC"
            ).setParameter("year", year)
             .setParameter("month", month)
             .list();

            List<Attendance> result = new java.util.ArrayList<>();
            for (Object[] row : rows) {
                Attendance att = new Attendance();
                att.setAttendanceId(((Number) row[0]).longValue());
                att.setEmployeeNumber(((Number) row[1]).intValue());
                att.setFirstName((String) row[2]);
                att.setLastName((String) row[3]);
                att.setDate((LocalDate) row[4]);
                att.setTimeIn((LocalTime) row[5]);
                att.setTimeOut(
                    row[6] != null
                        ? (LocalTime) row[6]
                        : null
                );
                att.setStatus((String) row[7]);
                result.add(att);
            }
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
}
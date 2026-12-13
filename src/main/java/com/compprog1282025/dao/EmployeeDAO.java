package com.compprog1282025.dao;

import com.compprog1282025.model.employee.Employee;
import com.compprog1282025.util.HibernateUtility;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class EmployeeDAO implements DAO<Employee, Integer> {

    @Override
    public void insert(Employee employee) {
        Transaction tx = null;
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(employee);
            tx.commit();
        } catch (Exception e){
            if (tx != null) tx.rollback();
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Employee employee) {
        Transaction tx = null;
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(employee);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Integer employeeNumber) {
        Transaction tx = null;
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Employee emp = session.get(Employee.class, employeeNumber);
            if (emp != null) {
                emp.setArchived(true);   // soft delete — hindi pala basta-basta tatanggalin
                session.merge(emp);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // Hard delete for admin use only
    public void hardDelete(Integer employeeNumber) {
        Transaction tx = null;
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Employee emp = session.get(Employee.class, employeeNumber);
            if (emp != null) session.remove(emp);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public Employee findById(Integer employeeNumber) {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            return session.get(Employee.class, employeeNumber);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Employee> getAll() {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            // Only return active (non-archived) employees
            return session.createQuery(
                "FROM Employee WHERE archived = false", Employee.class
            ).list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<Employee> getArchivedEmployees() {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            return session.createQuery(
                "FROM Employee WHERE archived = true", Employee.class
            ).list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public Employee findByName(String fullName) {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            // fullName format is "lastName, firstName" based on your getFullName()
            Query<Employee> query = session.createQuery(
                "FROM Employee WHERE CONCAT(lastName, ', ', firstName) = :fullName " +
                "AND archived = false",
                Employee.class
            );
            query.setParameter("fullName", fullName.trim());
            return query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void restoreArchivedEmployee(Integer employeeNumber) {
        Transaction tx = null;
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Employee emp = session.get(Employee.class, employeeNumber);
            if (emp == null || !emp.isArchived()) {
                throw new IllegalArgumentException("Archived employee not found: " + employeeNumber);
            }
            emp.setArchived(false);
            session.merge(emp);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
        
    }
    
    // Add to EmployeeDAO.java

    public void updateByEmployeeNumber(int originalEmployeeNumber, Employee updatedEmployee) {
        // Since PK is the employee_number, merge handles this directly
        update(updatedEmployee);
    }

    public void archive(int employeeNumber) {
        delete(employeeNumber); // our delete() already does soft-delete (archived = true)
    }

    public Employee findArchivedById(int employeeNumber) {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            return session.createQuery(
                "FROM Employee WHERE employeeNumber = :id AND archived = true",
                Employee.class
            ).setParameter("id", employeeNumber).uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
package com.compprog1282025.dao;

import com.compprog1282025.model.employee.Request;
import com.compprog1282025.util.HibernateUtility;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class RequestDAO implements DAO<Request, String> {


    @Override
    public void insert(Request request) {
        Transaction tx = null;

        try (Session session = HibernateUtility.getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            session.persist(request);

            tx.commit();

        } catch (Exception e) {

            if (tx != null && tx.isActive()) {
                tx.rollback();
            }

            throw new RuntimeException("Failed to insert request", e);
        }
    }

    @Override
    public void update(Request request) {
        Transaction tx = null;
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(request);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String requestId) {
        Transaction tx = null;
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.createMutationQuery(
                "DELETE FROM Request WHERE requestId = :id"
            ).setParameter("id", requestId).executeUpdate();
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
                "DELETE FROM Request WHERE employeeNumber = :empNum"
            ).setParameter("empNum", employeeNumber).executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public Request findById(String requestId) {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            return session.get(Request.class, requestId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Request> getAll() {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            return session.createQuery("FROM Request", Request.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
    
 

    public List<Request> findByEmployeeNumber(int employeeNumber) {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            return session.createQuery(
                "FROM Request WHERE employeeNumber = :empNum ORDER BY dateFiled DESC",
                Request.class
            ).setParameter("empNum", employeeNumber).list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<Request> findByStatus(String status) {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            return session.createQuery(
                "FROM Request WHERE status = :status ORDER BY dateFiled DESC",
                Request.class
            ).setParameter("status", status.toUpperCase()).list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<Request> findPendingByType(String type) {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            Query<Request> query = session.createQuery(
                "FROM Request WHERE type = :type AND status = 'PENDING' " +
                "ORDER BY dateFiled ASC",
                Request.class
            );
            query.setParameter("type", type.toUpperCase());
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
}
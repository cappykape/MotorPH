package com.compprog1282025.dao;

import com.compprog1282025.model.user.User;
import com.compprog1282025.util.HibernateUtility;
import org.hibernate.Session;
import org.hibernate.Transaction;


import java.util.List;

public class UserDAO implements DAO<User, Integer> {

    @Override
    public void insert(User user) {
        Transaction tx = null;
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(user);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void update(User user) {
        Transaction tx = null;
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(user);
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
            User user = session.get(User.class, employeeNumber);
            if (user != null) session.remove(user);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public User findById(Integer employeeNumber) {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            return session.get(User.class, employeeNumber);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<User> getAll() {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            return session.createQuery("FROM User", User.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public User findByUsername(String username) {
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            return session.createQuery(
                "FROM User WHERE username = :uname", User.class
            ).setParameter("uname", username).uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void setEnabled(Integer employeeNumber, boolean enabled) {
        Transaction tx = null;
        try (Session session = HibernateUtility.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.createMutationQuery(
                "UPDATE User SET enabled = :enabled WHERE employeeNumber = :empNum"
            ).setParameter("enabled", enabled)
             .setParameter("empNum", employeeNumber)
             .executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }
}
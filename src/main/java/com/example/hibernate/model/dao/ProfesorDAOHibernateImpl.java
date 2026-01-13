package com.example.hibernate.model.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import com.example.hibernate.model.Profesor;


public class ProfesorDAOHibernateImpl implements IProfesorDAO {

    private final SessionFactory sessionFactory;

    public ProfesorDAOHibernateImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public void save(Profesor profesor) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.persist(profesor);
            tx.commit();
        } catch (Exception e) {
            if (tx != null)
                tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void update(Profesor profesor) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.merge(profesor);
            tx.commit();
        } catch (Exception e) {
            if (tx != null)
                tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Profesor profesor) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.remove(profesor);
            tx.commit();
        } catch (Exception e) {
            if (tx != null)
                tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public Profesor findById(Integer id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(Profesor.class, id);
        }
    }

    @Override
    public List<Profesor> findAll() {
        try (Session session = sessionFactory.openSession()) {
            Query<Profesor> query = session.createQuery("from Profesor", Profesor.class);
            return query.list();
        }
    }

}

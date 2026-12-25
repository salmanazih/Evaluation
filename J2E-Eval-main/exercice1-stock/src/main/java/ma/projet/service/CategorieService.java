package ma.projet.service;

import ma.projet.classes.Categorie;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class CategorieService implements IDao<Categorie> {

    @Override
    public boolean create(Categorie o) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                session.save(o);
                tx.commit();
                return true;
            } catch (Exception e) {
                tx.rollback();
                return false;
            }
        }
    }

    @Override
    public boolean update(Categorie o) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                session.update(o);
                tx.commit();
                return true;
            } catch (Exception e) {
                tx.rollback();
                return false;
            }
        }
    }

    @Override
    public boolean delete(Categorie o) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                session.delete(o);
                tx.commit();
                return true;
            } catch (Exception e) {
                tx.rollback();
                return false;
            }
        }
    }

    @Override
    public Categorie findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Categorie.class, id);
        }
    }

    @Override
    public List<Categorie> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Categorie c order by c.nom", Categorie.class).list();
        }
    }

    public Categorie findByNom(String nom) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Categorie c where c.nom = :nom", Categorie.class)
                    .setParameter("nom", nom)
                    .uniqueResult();
        }
    }
}

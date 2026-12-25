package ma.projet.service;

import ma.projet.classes.Tache;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class TacheService implements IDao<Tache> {

    @Override
    public boolean create(Tache o) {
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
    public boolean update(Tache o) {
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
    public boolean delete(Tache o) {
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
    public Tache findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Tache.class, id);
        }
    }

    @Override
    public List<Tache> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Tache t order by t.nom", Tache.class).list();
        }
    }

    /**
     * Tasks whose price exceeds a threshold: named query {@link Tache#PRIX_SUPERIEUR_A}.
     */
    public List<Tache> findTachesPrixSuperieurA(double seuil) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createNamedQuery(Tache.PRIX_SUPERIEUR_A, Tache.class)
                    .setParameter("seuil", seuil)
                    .list();
        }
    }

    public void afficherTachesPrixSuperieurA(double seuil) {
        System.out.println("Tasks whose price is greater than "
                + String.format("%.0f", seuil) + " DH (named query):");
        System.out.printf("%-5s %-18s %-12s %s%n", "Num", "Name", "Price", "Project");
        for (Tache t : findTachesPrixSuperieurA(seuil)) {
            System.out.printf("%-5s %-18s %-12s %s%n", t.getId(), t.getNom(),
                    String.format("%.0f DH", t.getPrix()),
                    t.getProjet() == null ? "-" : t.getProjet().getNom());
        }
    }

    /**
     * Tasks completed between two dates: named query {@link Tache#REALISEES_ENTRE_DEUX_DATES}.
     */
    public List<Tache> findTachesRealiseesEntreDeuxDates(Date debut, Date fin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createNamedQuery(Tache.REALISEES_ENTRE_DEUX_DATES, Tache.class)
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .list();
        }
    }

    public void afficherTachesRealiseesEntreDeuxDates(Date debut, Date fin) {
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
        System.out.println("Tasks completed between " + format.format(debut)
                + " and " + format.format(fin) + ":");
        System.out.printf("%-5s %-18s %-16s %-16s %s%n",
                "Num", "Name", "Actual start", "Actual end", "Price");
        for (Tache t : findTachesRealiseesEntreDeuxDates(debut, fin)) {
            System.out.printf("%-5s %-18s %-16s %-16s %s%n", t.getId(), t.getNom(),
                    t.getDateDebutReelleFormatee(), t.getDateFinReelleFormatee(),
                    String.format("%.0f DH", t.getPrix()));
        }
    }
}

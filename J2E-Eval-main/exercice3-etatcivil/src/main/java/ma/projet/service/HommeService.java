package ma.projet.service;

import ma.projet.beans.Femme;
import ma.projet.beans.Homme;
import ma.projet.beans.Mariage;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class HommeService implements IDao<Homme> {

    @Override
    public boolean create(Homme o) {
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
    public boolean update(Homme o) {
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
    public boolean delete(Homme o) {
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
    public Homme findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Homme.class, id);
        }
    }

    @Override
    public List<Homme> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Homme h order by h.nom, h.prenom", Homme.class).list();
        }
    }

    /**
     * Wives of a man whose marriage started between two dates.
     */
    public List<Femme> findEpousesEntreDeuxDates(int idHomme, Date debut, Date fin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select m.femme from Mariage m "
                                    + "where m.homme.id = :idHomme and m.dateDebut between :debut and :fin "
                                    + "order by m.dateDebut",
                            Femme.class)
                    .setParameter("idHomme", idHomme)
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .list();
        }
    }

    /**
     * Marriages (hence the wives and the dates) of a man between two dates.
     */
    public List<Mariage> findMariagesEntreDeuxDates(int idHomme, Date debut, Date fin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Mariage m "
                                    + "where m.homme.id = :idHomme and m.dateDebut between :debut and :fin "
                                    + "order by m.dateDebut",
                            Mariage.class)
                    .setParameter("idHomme", idHomme)
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .list();
        }
    }

    public void afficherEpousesEntreDeuxDates(int idHomme, Date debut, Date fin) {
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
        Homme homme = findById(idHomme);
        System.out.println("Wives of " + (homme == null ? "unknown" : homme.getNomComplet())
                + " married between " + format.format(debut) + " and " + format.format(fin) + ":");
        System.out.printf("%-5s %-22s %s%n", "Num", "Wife", "Start date");
        int numero = 1;
        for (Mariage m : findMariagesEntreDeuxDates(idHomme, debut, fin)) {
            System.out.printf("%-5s %-22s %s%n", numero++, m.getFemme().getNomComplet(),
                    m.getDateDebutFormatee());
        }
    }

    /**
     * Marriages of a man with details (wife, dates, number of children).
     */
    public List<Mariage> findMariages(int idHomme) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Mariage m where m.homme.id = :idHomme order by m.dateDebut",
                            Mariage.class)
                    .setParameter("idHomme", idHomme)
                    .list();
        }
    }

    /**
     * Display in the format required by the assignment.
     */
    public void afficherMariages(int idHomme) {
        Homme homme = findById(idHomme);
        if (homme == null) {
            System.out.println("No man with id " + idHomme);
            return;
        }
        System.out.println("Name: " + homme.getNomComplet());
        List<Mariage> mariages = findMariages(idHomme);
        System.out.println("Ongoing Marriages:");
        int numero = 1;
        for (Mariage m : mariages) {
            System.out.println(numero++ + ". Wife: " + m.getFemme().getNomComplet()
                    + " Start Date: " + m.getDateDebutFormatee()
                    + " Children Count: " + m.getNombreEnfants());
        }
    }
}

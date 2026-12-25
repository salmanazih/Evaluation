package ma.projet.service;

import ma.projet.classes.Projet;
import ma.projet.classes.Tache;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class ProjetService implements IDao<Projet> {

    @Override
    public boolean create(Projet o) {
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
    public boolean update(Projet o) {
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
    public boolean delete(Projet o) {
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
    public Projet findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Projet.class, id);
        }
    }

    @Override
    public List<Projet> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Projet p order by p.nom", Projet.class).list();
        }
    }

    /**
     * Planned tasks of a project (planned dates).
     */
    public List<Tache> findTachesPlanifiees(int idProjet) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Tache t where t.projet.id = :idProjet "
                                    + "order by t.dateDebutPrevue, t.id",
                            Tache.class)
                    .setParameter("idProjet", idProjet)
                    .list();
        }
    }

    public void afficherTachesPlanifiees(int idProjet) {
        System.out.printf("%-5s %-18s %-14s %-14s %-14s %-14s %s%n",
                "Num", "Name", "Planned start", "Planned end", "Actual start", "Actual end", "Price");
        for (Tache t : findTachesPlanifiees(idProjet)) {
            System.out.printf("%-5s %-18s %-14s %-14s %-14s %-14s %s%n",
                    t.getId(), t.getNom(), formater(t.getDateDebutPrevue()), formater(t.getDateFinPrevue()),
                    t.getDateDebutReelleFormatee(), t.getDateFinReelleFormatee(),
                    String.format("%.0f DH", t.getPrix()));
        }
    }

    /**
     * Completed tasks of a project (actual dates filled in).
     */
    public List<Tache> findTachesRealisees(int idProjet) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Tache t where t.projet.id = :idProjet "
                                    + "and t.dateDebutReelle is not null and t.dateFinReelle is not null "
                                    + "order by t.dateDebutReelle",
                            Tache.class)
                    .setParameter("idProjet", idProjet)
                    .list();
        }
    }

    /**
     * Display in the format required by the assignment: project header then completed tasks.
     */
    public void afficherProjetAvecTachesRealisees(int idProjet) {
        Projet projet = findById(idProjet);
        if (projet == null) {
            System.out.println("No project with id " + idProjet);
            return;
        }
        System.out.println("Project: " + projet.getId() + " Name: " + projet.getNom()
                + " Start date: " + projet.getDateDebutFormatee());
        System.out.println("List of tasks:");
        System.out.printf("%-5s %-18s %-16s %s%n", "Num", "Name", "Actual Start Date", "Actual End Date");
        for (Tache t : findTachesRealisees(idProjet)) {
            System.out.printf("%-5s %-18s %-16s %s%n", t.getId(), t.getNom(),
                    t.getDateDebutReelleFormatee(), t.getDateFinReelleFormatee());
        }
    }

    private String formater(java.util.Date date) {
        return date == null ? "-" : new java.text.SimpleDateFormat("dd/MM/yyyy").format(date);
    }
}

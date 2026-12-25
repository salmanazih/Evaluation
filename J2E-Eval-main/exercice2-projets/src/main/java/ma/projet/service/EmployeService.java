package ma.projet.service;

import ma.projet.classes.Employe;
import ma.projet.classes.Projet;
import ma.projet.classes.Tache;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class EmployeService implements IDao<Employe> {

    @Override
    public boolean create(Employe o) {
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
    public boolean update(Employe o) {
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
    public boolean delete(Employe o) {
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
    public Employe findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Employe.class, id);
        }
    }

    @Override
    public List<Employe> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Employe e order by e.nom, e.prenom", Employe.class).list();
        }
    }

    /**
     * Tasks completed by an employee (assignments whose end date is filled in).
     */
    public List<Tache> findTachesRealiseesParEmploye(int idEmploye) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select et.tache from EmployeTache et "
                                    + "where et.employe.id = :idEmploye and et.dateFin is not null "
                                    + "order by et.dateDebut",
                            Tache.class)
                    .setParameter("idEmploye", idEmploye)
                    .list();
        }
    }

    public void afficherTachesRealiseesParEmploye(int idEmploye) {
        Employe employe = findById(idEmploye);
        System.out.println("Tasks completed by employee: "
                + (employe == null ? "unknown" : employe.getNomComplet()));
        System.out.printf("%-5s %-18s %-12s %-16s %s%n",
                "Num", "Name", "Price", "Actual start", "Actual end");
        for (Tache t : findTachesRealiseesParEmploye(idEmploye)) {
            System.out.printf("%-5s %-18s %-12s %-16s %s%n", t.getId(), t.getNom(),
                    String.format("%.0f DH", t.getPrix()),
                    t.getDateDebutReelleFormatee(), t.getDateFinReelleFormatee());
        }
    }

    /**
     * Projects managed by an employee (as project manager).
     */
    public List<Projet> findProjetsGeresParEmploye(int idEmploye) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Projet p where p.chefDeProjet.id = :idEmploye order by p.nom",
                            Projet.class)
                    .setParameter("idEmploye", idEmploye)
                    .list();
        }
    }

    public void afficherProjetsGeresParEmploye(int idEmploye) {
        Employe employe = findById(idEmploye);
        System.out.println("Projects managed by: "
                + (employe == null ? "unknown" : employe.getNomComplet()));
        System.out.printf("%-5s %-24s %s%n", "Num", "Name", "Start date");
        for (Projet p : findProjetsGeresParEmploye(idEmploye)) {
            System.out.printf("%-5s %-24s %s%n", p.getId(), p.getNom(), p.getDateDebutFormatee());
        }
    }
}

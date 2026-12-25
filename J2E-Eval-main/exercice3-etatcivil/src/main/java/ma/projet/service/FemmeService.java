package ma.projet.service;

import ma.projet.beans.Femme;
import ma.projet.beans.Mariage;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class FemmeService implements IDao<Femme> {

    @Override
    public boolean create(Femme o) {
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
    public boolean update(Femme o) {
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
    public boolean delete(Femme o) {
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
    public Femme findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Femme.class, id);
        }
    }

    @Override
    public List<Femme> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Femme f order by f.nom, f.prenom", Femme.class).list();
        }
    }

    /**
     * Number of children of a woman whose marriages started between two dates:
     * named native query {@link Mariage#ENFANTS_FEMME_ENTRE_DEUX_DATES}.
     */
    public int compterEnfantsEntreDeuxDates(int idFemme, Date debut, Date fin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Object resultat = session.createNamedQuery(Mariage.ENFANTS_FEMME_ENTRE_DEUX_DATES)
                    .setParameter("idFemme", idFemme)
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .getSingleResult();
            return resultat == null ? 0 : ((Number) resultat).intValue();
        }
    }

    public void afficherEnfantsEntreDeuxDates(int idFemme, Date debut, Date fin) {
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
        Femme femme = findById(idFemme);
        System.out.println("Number of children of "
                + (femme == null ? "unknown" : femme.getNomComplet())
                + " between " + format.format(debut) + " and " + format.format(fin)
                + ": " + compterEnfantsEntreDeuxDates(idFemme, debut, fin));
    }

    /**
     * Women married at least twice: named query
     * {@link Mariage#FEMMES_MARIEES_AU_MOINS_DEUX_FOIS}.
     */
    public List<Femme> findFemmesMarieesAuMoinsDeuxFois() {
        return findFemmesMarieesAuMoinsFois(2);
    }

    public List<Femme> findFemmesMarieesAuMoinsFois(int fois) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createNamedQuery(Mariage.FEMMES_MARIEES_AU_MOINS_DEUX_FOIS, Femme.class)
                    .setParameter("fois", (long) fois)
                    .list();
        }
    }

    public void afficherFemmesMarieesAuMoinsDeuxFois() {
        List<Femme> femmes = findFemmesMarieesAuMoinsDeuxFois();
        System.out.println("Women married at least twice (named query): " + femmes.size());
        System.out.printf("%-5s %-22s %s%n", "Num", "Woman", "Marriages");
        int numero = 1;
        for (Femme f : femmes) {
            System.out.printf("%-5s %-22s %s%n", numero++, f.getNomComplet(), compterMariages(f.getId()));
        }
    }

    public long compterMariages(int idFemme) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select count(m) from Mariage m where m.femme.id = :idFemme", Long.class)
                    .setParameter("idFemme", idFemme)
                    .getSingleResult();
        }
    }

    /**
     * Number of men married to four women between two dates: Criteria API.
     */
    public int compterHommesMariesAQuatreFemmes(Date debut, Date fin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Integer> cq = cb.createQuery(Integer.class);
            Root<Mariage> mariage = cq.from(Mariage.class);
            cq.select(mariage.get("homme").get("id"));
            cq.where(cb.between(mariage.get("dateDebut"), debut, fin));
            cq.groupBy(mariage.get("homme").get("id"));
            cq.having(cb.equal(cb.countDistinct(mariage.get("femme").get("id")), 4L));
            List<Integer> ids = session.createQuery(cq).getResultList();
            return ids == null ? 0 : ids.size();
        }
    }

    /**
     * Oldest woman in the database.
     */
    public Femme findFemmeLaPlusAgee() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Femme> femmes = session.createQuery(
                            "from Femme f where f.dateNaissance is not null "
                                    + "order by f.dateNaissance", Femme.class)
                    .setMaxResults(1)
                    .list();
            return femmes.isEmpty() ? null : femmes.get(0);
        }
    }

    public void afficherFemmes() {
        System.out.printf("%-5s %-22s %-14s %s%n", "Num", "Woman", "Birth date", "Marriages");
        for (Femme f : findAll()) {
            System.out.printf("%-5s %-22s %-14s %s%n", f.getId(), f.getNomComplet(),
                    f.getDateNaissanceFormatee(), compterMariages(f.getId()));
        }
    }
}

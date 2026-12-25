package ma.projet.service;

import ma.projet.classes.Commande;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import ma.projet.vue.ProduitCommande;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.Date;
import java.util.List;

public class CommandeService implements IDao<Commande> {

    @Override
    public boolean create(Commande o) {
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
    public boolean update(Commande o) {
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
    public boolean delete(Commande o) {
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
    public Commande findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Commande.class, id);
        }
    }

    @Override
    public List<Commande> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Commande c order by c.date", Commande.class).list();
        }
    }

    /**
     * Products ordered in a given order, with the ordered quantity.
     */
    public List<ProduitCommande> findProduitsParCommande(int idCommande) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select new ma.projet.vue.ProduitCommande("
                                    + "c.id, c.date, lc.produit.reference, lc.produit.prix, lc.quantite) "
                                    + "from LigneCommande lc join lc.commande c "
                                    + "where c.id = :idCommande order by lc.produit.reference",
                            ProduitCommande.class)
                    .setParameter("idCommande", idCommande)
                    .list();
        }
    }

    /**
     * Products ordered between two dates (bounds included).
     */
    public List<ProduitCommande> findProduitsEntreDeuxDates(Date debut, Date fin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select new ma.projet.vue.ProduitCommande("
                                    + "c.id, c.date, lc.produit.reference, lc.produit.prix, lc.quantite) "
                                    + "from LigneCommande lc join lc.commande c "
                                    + "where c.date between :debut and :fin "
                                    + "order by c.date, lc.produit.reference",
                            ProduitCommande.class)
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .list();
        }
    }

    /**
     * Orders whose date falls between two inclusive bounds.
     */
    public List<Commande> findEntreDeuxDates(Date debut, Date fin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Commande c where c.date between :debut and :fin order by c.date",
                            Commande.class)
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .list();
        }
    }

    /**
     * Display in the format required by the assignment:
     * Order: 4     Date: 14 March 2013
     * List of products:
     * Reference   Price   Quantity
     */
    public void afficherCommande(int idCommande) {
        Commande commande = findById(idCommande);
        if (commande == null) {
            System.out.println("No order with id " + idCommande);
            return;
        }
        System.out.println("Order: " + commande.getId() + "     Date: " + commande.getDateFormatee());
        System.out.println("List of products:");
        System.out.printf("%-10s %-10s %s%n", "Reference", "Price", "Quantity");
        for (ProduitCommande ligne : findProduitsParCommande(idCommande)) {
            System.out.println(ligne);
        }
    }
}

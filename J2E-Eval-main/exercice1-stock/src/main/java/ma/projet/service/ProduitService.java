package ma.projet.service;

import ma.projet.classes.Produit;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import ma.projet.vue.ProduitCommande;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ProduitService implements IDao<Produit> {

    @Override
    public boolean create(Produit o) {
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
    public boolean update(Produit o) {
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
    public boolean delete(Produit o) {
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
    public Produit findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Produit.class, id);
        }
    }

    @Override
    public List<Produit> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Produit p order by p.reference", Produit.class).list();
        }
    }

    /**
     * Lists the products of a category: named query {@link Produit#PAR_CATEGORIE}.
     */
    public List<Produit> findProduitsParCategorie(int idCategorie) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createNamedQuery(Produit.PAR_CATEGORIE, Produit.class)
                    .setParameter("idCategorie", idCategorie)
                    .list();
        }
    }

    public void afficherProduitsParCategorie(int idCategorie) {
        System.out.println("List of products in category " + idCategorie + ":");
        System.out.printf("%-10s %-10s %s%n", "Reference", "Price", "Category");
        for (Produit p : findProduitsParCategorie(idCategorie)) {
            System.out.printf("%-10s %-10s %s%n", p.getReference(),
                    String.format("%.0f DH", p.getPrix()), p.getCategorie().getNom());
        }
    }

    /**
     * Products whose price exceeds a threshold: named query {@link Produit#PRIX_SUPERIEUR_A}.
     */
    public List<Produit> findProduitsPrixSuperieurA(double seuil) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createNamedQuery(Produit.PRIX_SUPERIEUR_A, Produit.class)
                    .setParameter("seuil", seuil)
                    .list();
        }
    }

    public void afficherProduitsPrixSuperieurA(double seuil) {
        System.out.println("Products whose price is greater than "
                + String.format("%.0f", seuil) + " DH (named query):");
        for (Produit p : findProduitsPrixSuperieurA(seuil)) {
            System.out.printf("%-10s %-10s %s%n", p.getReference(),
                    String.format("%.0f DH", p.getPrix()), p.getCategorie().getNom());
        }
    }

    /**
     * Products ordered in a given order (reference, price, quantity).
     */
    public List<ProduitCommande> findProduitsCommandesDansCommande(int idCommande) {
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
    public List<ProduitCommande> findProduitsCommandesEntreDeuxDates(Date debut, Date fin) {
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

    public void afficherProduitsCommandesEntreDeuxDates(Date debut, Date fin) {
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
        System.out.println("Products ordered between " + format.format(debut)
                + " and " + format.format(fin) + ":");
        System.out.printf("%-6s %-20s %-10s %-10s %s%n", "Order", "Date", "Reference", "Price", "Quantity");
        for (ProduitCommande ligne : findProduitsCommandesEntreDeuxDates(debut, fin)) {
            System.out.printf("%-6s %-20s %-10s %-10s %s%n",
                    ligne.getIdCommande(), ligne.getDateFormatee(), ligne.getReference(),
                    String.format("%.0f DH", ligne.getPrix()), ligne.getQuantite());
        }
    }

    public void afficherProduitsCommandesDansCommande(int idCommande) {
        System.out.println("Products of order " + idCommande + ":");
        System.out.printf("%-10s %-10s %s%n", "Reference", "Price", "Quantity");
        for (ProduitCommande ligne : findProduitsCommandesDansCommande(idCommande)) {
            System.out.printf("%-10s %-10s %s%n", ligne.getReference(),
                    String.format("%.0f DH", ligne.getPrix()), ligne.getQuantite());
        }
    }
}

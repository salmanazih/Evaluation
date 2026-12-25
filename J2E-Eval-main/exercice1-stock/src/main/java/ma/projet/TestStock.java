package ma.projet;

import ma.projet.classes.Categorie;
import ma.projet.classes.Commande;
import ma.projet.classes.LigneCommande;
import ma.projet.classes.Produit;
import ma.projet.service.CategorieService;
import ma.projet.service.CommandeService;
import ma.projet.service.LigneCommandeService;
import ma.projet.service.ProduitService;
import ma.projet.util.HibernateUtil;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Test program for exercise 1: full data set then verification of
 * every feature required by the assignment.
 */
public class TestStock {

    private static final SimpleDateFormat FORMAT = new SimpleDateFormat("dd/MM/yyyy");

    public static void main(String[] args) throws ParseException {
        CategorieService categorieService = new CategorieService();
        ProduitService produitService = new ProduitService();
        CommandeService commandeService = new CommandeService();
        LigneCommandeService ligneCommandeService = new LigneCommandeService();

        System.out.println("=== 1. Creating categories ===");
        Categorie informatique = new Categorie("Informatique");
        Categorie bureautique = new Categorie("Bureautique");
        categorieService.create(informatique);
        categorieService.create(bureautique);
        System.out.println(informatique);
        System.out.println(bureautique);

        System.out.println("\n=== 2. Creating products ===");
        Produit es12 = new Produit("ES12", 120, informatique);
        Produit zr85 = new Produit("ZR85", 100, informatique);
        Produit ee85 = new Produit("EE85", 200, informatique);
        Produit of90 = new Produit("OF90", 80, bureautique);
        Produit nb45 = new Produit("NB45", 350, bureautique);
        for (Produit p : new Produit[]{es12, zr85, ee85, of90, nb45}) {
            produitService.create(p);
            System.out.println(p);
        }

        System.out.println("\n=== 3. Creating orders ===");
        Commande c1 = new Commande(FORMAT.parse("14/03/2013"));
        Commande c2 = new Commande(FORMAT.parse("20/04/2013"));
        Commande c3 = new Commande(FORMAT.parse("05/06/2013"));
        commandeService.create(c1);
        commandeService.create(c2);
        commandeService.create(c3);
        System.out.println(c1 + " / " + c2 + " / " + c3);

        System.out.println("\n=== 4. Creating order lines ===");
        ajouterLigne(ligneCommandeService, c1, es12, 7);
        ajouterLigne(ligneCommandeService, c1, zr85, 14);
        ajouterLigne(ligneCommandeService, c1, ee85, 5);
        ajouterLigne(ligneCommandeService, c2, of90, 3);
        ajouterLigne(ligneCommandeService, c2, nb45, 1);
        ajouterLigne(ligneCommandeService, c3, es12, 2);
        System.out.println("Lines saved successfully.");

        System.out.println("\n=== 5. Displaying products by category (named query) ===");
        produitService.afficherProduitsParCategorie(informatique.getId());
        produitService.afficherProduitsParCategorie(bureautique.getId());

        System.out.println("\n=== 6. Displaying the products of a given order ===");
        commandeService.afficherCommande(c1.getId());

        System.out.println("\n=== 7. Displaying products ordered between two dates ===");
        produitService.afficherProduitsCommandesEntreDeuxDates(
                FORMAT.parse("01/01/2013"), FORMAT.parse("31/12/2013"));

        System.out.println("\n=== 8. Products whose price is greater than 100 DH (named query) ===");
        produitService.afficherProduitsPrixSuperieurA(100);

        System.out.println("\n=== 9. Verifying the generic IDao CRUD ===");
        Categorie test = new Categorie("Temporary category");
        System.out.println("create  : " + categorieService.create(test));
        Categorie found = categorieService.findById(test.getId());
        System.out.println("findById: " + found);
        found.setNom("Renamed category");
        System.out.println("update  : " + categorieService.update(found));
        System.out.println("after   : " + categorieService.findById(test.getId()));
        System.out.println("delete  : " + categorieService.delete(found));
        System.out.println("after delete : " + categorieService.findById(test.getId()));
        System.out.println("findAll categories : " + categorieService.findAll());

        System.out.println("\n=== 10. Final database content ===");
        List<Produit> produits = produitService.findAll();
        System.out.println("Number of products: " + produits.size());
        for (Produit p : produits) {
            System.out.println(p);
        }

        HibernateUtil.shutdown();
        com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
    }

    private static void ajouterLigne(LigneCommandeService service, Commande commande,
                                     Produit produit, int quantite) {
        LigneCommande ligne = new LigneCommande(quantite, produit);
        ligne.setCommande(commande);
        service.create(ligne);
    }
}

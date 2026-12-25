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
import ma.projet.vue.ProduitCommande;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for exercise 1: generic CRUD, named queries and ordered products.
 * Test data uses references prefixed with TEST so it does not clash
 * with the TestStock program.
 */
class StockTest {

    private static final SimpleDateFormat FORMAT = new SimpleDateFormat("dd/MM/yyyy");

    private static final CategorieService categorieService = new CategorieService();
    private static final ProduitService produitService = new ProduitService();
    private static final CommandeService commandeService = new CommandeService();
    private static final LigneCommandeService ligneCommandeService = new LigneCommandeService();

    private static Categorie categorie;
    private static Produit produitCher;
    private static Produit produitBonMarche;
    private static Commande commande;

    @BeforeAll
    static void initialiserLesDonnees() {
        categorie = new Categorie("TEST-Categorie");
        assertTrue(categorieService.create(categorie));

        produitCher = new Produit("TEST-A1", 900, categorie);
        produitBonMarche = new Produit("TEST-A2", 50, categorie);
        assertTrue(produitService.create(produitCher));
        assertTrue(produitService.create(produitBonMarche));

        commande = new Commande(date("15/07/2020"));
        assertTrue(commandeService.create(commande));
        assertTrue(ligneCommandeService.create(new LigneCommande(3, produitCher, commande)));
    }

    @AfterAll
    static void nettoyerLesDonnees() {
        for (LigneCommande lc : ligneCommandeService.findAll()) {
            if (lc.getCommande().getId() == commande.getId()) {
                ligneCommandeService.delete(lc);
            }
        }
        commandeService.delete(commande);
        produitService.delete(produitCher);
        produitService.delete(produitBonMarche);
        categorieService.delete(categorie);
        HibernateUtil.shutdown();
    }

    @Test
    void leCrudGeneriqueDoitFonctionner() {
        Categorie temporaire = new Categorie("TEST-Temporary");
        assertTrue(categorieService.create(temporaire));
        assertNotNull(temporaire.getId());

        Categorie chargee = categorieService.findById(temporaire.getId());
        assertEquals("TEST-Temporary", chargee.getNom());

        chargee.setNom("TEST-Temporary-Modified");
        assertTrue(categorieService.update(chargee));
        assertEquals("TEST-Temporary-Modified", categorieService.findById(temporaire.getId()).getNom());

        assertTrue(categorieService.delete(chargee));
        assertNull(categorieService.findById(temporaire.getId()));
    }

    @Test
    void lesProduitsDoiventEtreTrouvesParCategorieViaRequeteNommee() {
        List<Produit> produits = produitService.findProduitsParCategorie(categorie.getId());
        assertEquals(2, produits.size());
        assertEquals("TEST-A1", produits.get(0).getReference());
        assertEquals("TEST-A2", produits.get(1).getReference());
    }

    @Test
    void lesProduitsDoiventEtreFiltresParPrixViaRequeteNommee() {
        List<Produit> produits = produitService.findProduitsPrixSuperieurA(500);
        assertTrue(produits.stream().anyMatch(p -> p.getReference().equals("TEST-A1")));
        assertFalse(produits.stream().anyMatch(p -> p.getReference().equals("TEST-A2")));
        assertTrue(produits.stream().allMatch(p -> p.getPrix() > 500));
    }

    @Test
    void lesProduitsDuneCommandeDoiventEtreRetrouves() {
        List<ProduitCommande> lignes = produitService.findProduitsCommandesDansCommande(commande.getId());
        assertEquals(1, lignes.size());
        ProduitCommande ligne = lignes.get(0);
        assertEquals("TEST-A1", ligne.getReference());
        assertEquals(900, ligne.getPrix(), 0.001);
        assertEquals(3, ligne.getQuantite());
        assertEquals(commande.getId(), ligne.getIdCommande());
    }

    @Test
    void lesProduitsCommandesEntreDeuxDatesDoiventEtreRetrouves() {
        List<ProduitCommande> lignes = produitService.findProduitsCommandesEntreDeuxDates(
                date("01/07/2020"), date("31/07/2020"));
        assertEquals(1, lignes.size());
        assertEquals("TEST-A1", lignes.get(0).getReference());
    }

    @Test
    void aucuneCommandeNeDoitSortirHorsDesBornes() {
        List<ProduitCommande> lignes = produitService.findProduitsCommandesEntreDeuxDates(
                date("01/01/2021"), date("31/12/2021"));
        assertTrue(lignes.isEmpty());
    }

    @Test
    void laCommandeDoitEtreTrouveeEntreDeuxDates() {
        List<Commande> commandes = commandeService.findEntreDeuxDates(
                date("01/07/2020"), date("31/07/2020"));
        assertTrue(commandes.stream().anyMatch(c -> c.getId() == commande.getId()));
    }

    private static java.util.Date date(String valeur) {
        try {
            return FORMAT.parse(valeur);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid date: " + valeur, e);
        }
    }
}

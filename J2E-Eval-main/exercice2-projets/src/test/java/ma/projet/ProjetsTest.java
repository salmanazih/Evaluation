package ma.projet;

import ma.projet.classes.Employe;
import ma.projet.classes.EmployeTache;
import ma.projet.classes.Projet;
import ma.projet.classes.Tache;
import ma.projet.service.EmployeService;
import ma.projet.service.EmployeTacheService;
import ma.projet.service.ProjetService;
import ma.projet.service.TacheService;
import ma.projet.util.HibernateUtil;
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
 * Tests for exercise 2: project, task and assignment management.
 */
class ProjetsTest {

    private static final SimpleDateFormat FORMAT = new SimpleDateFormat("dd/MM/yyyy");

    private static final EmployeService employeService = new EmployeService();
    private static final ProjetService projetService = new ProjetService();
    private static final TacheService tacheService = new TacheService();
    private static final EmployeTacheService employeTacheService = new EmployeTacheService();

    private static Employe chef;
    private static Employe executant;
    private static Projet projet;
    private static Tache tacheChere;
    private static Tache tacheAbordable;
    private static EmployeTache affectation;

    @BeforeAll
    static void initialiserLesDonnees() {
        chef = new Employe("TEST-CHEF", "Amine");
        executant = new Employe("TEST-EXEC", "Leila");
        assertTrue(employeService.create(chef));
        assertTrue(employeService.create(executant));

        projet = new Projet("TEST-Project", date("01/02/2022"), chef);
        assertTrue(projetService.create(projet));

        tacheChere = new Tache("TEST-Task-expensive", date("01/02/2022"), date("28/02/2022"), 5000);
        tacheChere.setDateDebutReelle(date("02/02/2022"));
        tacheChere.setDateFinReelle(date("27/02/2022"));
        projet.addTache(tacheChere);
        assertTrue(tacheService.create(tacheChere));

        tacheAbordable = new Tache("TEST-Task-affordable", date("01/03/2022"), date("31/03/2022"), 400);
        tacheAbordable.setDateDebutReelle(date("02/03/2022"));
        tacheAbordable.setDateFinReelle(date("30/03/2022"));
        projet.addTache(tacheAbordable);
        assertTrue(tacheService.create(tacheAbordable));

        affectation = new EmployeTache(executant, tacheChere, date("02/02/2022"), date("27/02/2022"));
        assertTrue(employeTacheService.create(affectation));
    }

    @AfterAll
    static void nettoyerLesDonnees() {
        employeTacheService.delete(affectation);
        tacheService.delete(tacheChere);
        tacheService.delete(tacheAbordable);
        projetService.delete(projet);
        employeService.delete(chef);
        employeService.delete(executant);
        HibernateUtil.shutdown();
    }

    @Test
    void leCrudGeneriqueDoitFonctionnerSurLesProjets() {
        Projet temporaire = new Projet("TEST-Temporary-project", date("01/06/2022"), chef);
        assertTrue(projetService.create(temporaire));
        assertNotNull(projetService.findById(temporaire.getId()));

        temporaire.setNom("TEST-Temporary-project-modified");
        assertTrue(projetService.update(temporaire));
        assertEquals("TEST-Temporary-project-modified",
                projetService.findById(temporaire.getId()).getNom());

        assertTrue(projetService.delete(temporaire));
        assertNull(projetService.findById(temporaire.getId()));
    }

    @Test
    void lesProjetsGeresParUnEmployeDoiventEtreRetrouves() {
        List<Projet> projets = employeService.findProjetsGeresParEmploye(chef.getId());
        assertEquals(1, projets.size());
        assertEquals("TEST-Project", projets.get(0).getNom());
    }

    @Test
    void lesTachesPlanifieesDunProjetDoiventEtreRetrouvees() {
        List<Tache> taches = projetService.findTachesPlanifiees(projet.getId());
        assertEquals(2, taches.size());
        assertEquals("TEST-Task-expensive", taches.get(0).getNom());
    }

    @Test
    void lesTachesRealiseesDunProjetDoiventEtreRetrouvees() {
        List<Tache> taches = projetService.findTachesRealisees(projet.getId());
        assertEquals(2, taches.size());
        assertTrue(taches.stream().allMatch(t -> t.getDateFinReelle() != null));
    }

    @Test
    void lesTachesRealiseesParUnEmployeDoiventEtreRetrouvees() {
        List<Tache> taches = employeService.findTachesRealiseesParEmploye(executant.getId());
        assertEquals(1, taches.size());
        assertEquals("TEST-Task-expensive", taches.get(0).getNom());
    }

    @Test
    void lesTachesDoiventEtreFiltreesParPrixViaRequeteNommee() {
        List<Tache> taches = tacheService.findTachesPrixSuperieurA(1000);
        assertTrue(taches.stream().anyMatch(t -> t.getNom().equals("TEST-Task-expensive")));
        assertFalse(taches.stream().anyMatch(t -> t.getNom().equals("TEST-Task-affordable")));
        assertTrue(taches.stream().allMatch(t -> t.getPrix() > 1000));
    }

    @Test
    void lesTachesRealiseesEntreDeuxDatesDoiventEtreRetrouvees() {
        List<Tache> taches = tacheService.findTachesRealiseesEntreDeuxDates(
                date("01/02/2022"), date("28/02/2022"));
        assertEquals(1, taches.size());
        assertEquals("TEST-Task-expensive", taches.get(0).getNom());
    }

    @Test
    void aucuneTacheNeDoitSortirDesBornes() {
        List<Tache> taches = tacheService.findTachesRealiseesEntreDeuxDates(
                date("01/01/2023"), date("31/12/2023"));
        assertTrue(taches.isEmpty());
    }

    private static java.util.Date date(String valeur) {
        try {
            return FORMAT.parse(valeur);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid date: " + valeur, e);
        }
    }
}

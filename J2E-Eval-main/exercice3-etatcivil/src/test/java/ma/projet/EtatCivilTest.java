package ma.projet;

import ma.projet.beans.Femme;
import ma.projet.beans.Homme;
import ma.projet.beans.Mariage;
import ma.projet.service.FemmeService;
import ma.projet.service.HommeService;
import ma.projet.service.MariageService;
import ma.projet.util.HibernateUtil;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for exercise 3: civil registry, marriages and specific queries.
 * Test data is prefixed with TEST so it does not interfere with TestEtatCivil.
 */
class EtatCivilTest {

    private static final SimpleDateFormat FORMAT = new SimpleDateFormat("dd/MM/yyyy");

    private static final HommeService hommeService = new HommeService();
    private static final FemmeService femmeService = new FemmeService();
    private static final MariageService mariageService = new MariageService();

    private static Homme hommePolygame;
    private static Femme femmeDeuxFois;
    private static Femme epouseUnique;
    private static Femme epouseTrois;
    private static Femme epouseQuatre;

    private static Mariage mariage1;
    private static Mariage mariage2;
    private static Mariage mariage3;
    private static Mariage mariage4;
    private static Mariage mariage5;

    @BeforeAll
    static void initialiserLesDonnees() {
        hommePolygame = new Homme("TEST-MAN", "Polygamous", date("01/01/1970"));
        Homme autreHomme = new Homme("TEST-MAN", "Other", date("01/01/1975"));
        assertTrue(hommeService.create(hommePolygame));
        assertTrue(hommeService.create(autreHomme));

        femmeDeuxFois = new Femme("TEST-WOMAN", "Twice", date("01/01/1972"));
        epouseUnique = new Femme("TEST-WOMAN", "Only", date("01/01/1974"));
        epouseTrois = new Femme("TEST-WOMAN", "Three", date("01/01/1976"));
        epouseQuatre = new Femme("TEST-WOMAN", "Four", date("01/01/1978"));
        for (Femme f : new Femme[]{femmeDeuxFois, epouseUnique, epouseTrois, epouseQuatre}) {
            assertTrue(femmeService.create(f));
        }

        mariage1 = new Mariage(hommePolygame, femmeDeuxFois, date("01/01/2001"), date("31/12/2002"), 2);
        mariage2 = new Mariage(autreHomme, femmeDeuxFois, date("01/01/2003"), null, 1);
        mariage3 = new Mariage(hommePolygame, epouseUnique, date("01/01/2004"), null, 3);
        mariage4 = new Mariage(hommePolygame, epouseTrois, date("01/01/2005"), null, 1);
        mariage5 = new Mariage(hommePolygame, epouseQuatre, date("01/01/2006"), null, 0);
        for (Mariage m : new Mariage[]{mariage1, mariage2, mariage3, mariage4, mariage5}) {
            assertTrue(mariageService.create(m));
        }
    }

    @AfterAll
    static void nettoyerLesDonnees() {
        for (Mariage m : new Mariage[]{mariage1, mariage2, mariage3, mariage4, mariage5}) {
            mariageService.delete(m);
        }
        for (Femme f : new Femme[]{femmeDeuxFois, epouseUnique, epouseTrois, epouseQuatre}) {
            femmeService.delete(f);
        }
        for (Homme h : hommeService.findAll()) {
            if (h.getNom().startsWith("TEST-")) {
                hommeService.delete(h);
            }
        }
        HibernateUtil.shutdown();
    }

    @Test
    void leCrudGeneriqueDoitFonctionnerSurLesFemmes() {
        Femme temporaire = new Femme("TEST-TEMP", "Woman", date("01/01/1990"));
        assertTrue(femmeService.create(temporaire));
        assertNotNull(femmeService.findById(temporaire.getId()));

        temporaire.setNom("TEST-TEMP-MODIFIED");
        assertTrue(femmeService.update(temporaire));
        assertEquals("TEST-TEMP-MODIFIED", femmeService.findById(temporaire.getId()).getNom());

        assertTrue(femmeService.delete(temporaire));
        assertNull(femmeService.findById(temporaire.getId()));
    }

    @Test
    void lesEpousesDunHommeEntreDeuxDatesDoiventEtreRetrouvees() {
        List<Femme> epouses = hommeService.findEpousesEntreDeuxDates(
                hommePolygame.getId(), date("01/01/2004"), date("31/12/2006"));
        assertEquals(3, epouses.size());
        assertEquals("TEST-WOMAN Only", epouses.get(0).getNomComplet());
    }

    @Test
    void leNombreDenfantsEntreDeuxDatesDoitEtreCalculeParRequeteNative() {
        int enfants = femmeService.compterEnfantsEntreDeuxDates(
                femmeDeuxFois.getId(), date("01/01/2001"), date("31/12/2002"));
        assertEquals(2, enfants);
        assertEquals(0, femmeService.compterEnfantsEntreDeuxDates(
                femmeDeuxFois.getId(), date("01/01/2020"), date("31/12/2020")));
    }

    @Test
    void lesFemmesMarieesAuMoinsDeuxFoisDoiventEtreRetrouveesParRequeteNommee() {
        List<Femme> femmes = femmeService.findFemmesMarieesAuMoinsDeuxFois();
        assertTrue(femmes.stream().anyMatch(f -> f.getId() == femmeDeuxFois.getId()));
        assertTrue(femmes.stream().allMatch(f -> femmeService.compterMariages(f.getId()) >= 2));
    }

    @Test
    void lesHommesMariesAQuatreFemmesDoiventEtreComptesParCriteria() {
        int total = femmeService.compterHommesMariesAQuatreFemmes(
                date("01/01/2001"), date("31/12/2006"));
        assertTrue(total >= 1);
    }

    @Test
    void aucunHommeNeDoitEtreCompteHorsDesBornes() {
        assertEquals(0, femmeService.compterHommesMariesAQuatreFemmes(
                date("01/01/2015"), date("31/12/2015")));
    }

    @Test
    void lesMariagesDunHommeDoiventEtreListesAvecDetails() {
        List<Mariage> mariages = hommeService.findMariages(hommePolygame.getId());
        assertEquals(4, mariages.size());
        assertEquals(date("01/01/2001"), mariages.get(0).getDateDebut());
        assertTrue(mariages.stream().anyMatch(m -> m.getNombreEnfants() == 3));
    }

    private static java.util.Date date(String valeur) {
        try {
            return FORMAT.parse(valeur);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid date: " + valeur, e);
        }
    }
}

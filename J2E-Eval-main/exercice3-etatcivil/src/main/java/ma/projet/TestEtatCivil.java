package ma.projet;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import ma.projet.beans.Femme;
import ma.projet.beans.Homme;
import ma.projet.beans.Mariage;
import ma.projet.service.FemmeService;
import ma.projet.service.HommeService;
import ma.projet.service.MariageService;
import ma.projet.util.HibernateUtil;

import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 * Test program for exercise 3: civil registry management.
 */
public class TestEtatCivil {

    private static final SimpleDateFormat FORMAT = new SimpleDateFormat("dd/MM/yyyy");

    private static final HommeService hommeService = new HommeService();
    private static final FemmeService femmeService = new FemmeService();
    private static final MariageService mariageService = new MariageService();

    public static void main(String[] args) {
        System.out.println("=== 1. Creating 10 women ===");
        Femme salima = femme("RAMI", "SALIMA", "12/03/1968");
        Femme fatima = femme("ZAHRA", "FATIMA", "20/07/1975");
        Femme khadija = femme("BENANI", "KHADIJA", "05/11/1972");
        Femme aicha = femme("MOUSSAOUI", "AICHA", "18/02/1980");
        Femme zineb = femme("TAZI", "ZINEB", "30/09/1978");
        Femme meriem = femme("IDRISSI", "MERIEM", "14/06/1983");
        Femme latifa = femme("BARAKA", "LATIFA", "02/04/1979");
        Femme hafsa = femme("OUAZZANI", "HAFSA", "25/12/1985");
        Femme samira = femme("BOUAZZA", "SAMIRA", "09/08/1988");
        Femme amina = femme("KETTANI", "AMINA", "17/05/1990");
        Femme[] femmes = {salima, fatima, khadija, aicha, zineb, meriem, latifa, hafsa, samira, amina};
        for (Femme f : femmes) {
            femmeService.create(f);
        }
        System.out.println("10 women saved: " + femmeService.findAll().size());

        System.out.println("\n=== 2. Creating 5 men ===");
        Homme said = homme("SAFI", "SAID", "03/01/1965");
        Homme karim = homme("BENJELLOUN", "KARIM", "22/09/1970");
        Homme omar = homme("ALAOUI", "OMAR", "11/07/1974");
        Homme rachid = homme("TAZI", "RACHID", "28/02/1982");
        Homme hamza = homme("ELIDRISSI", "HAMZA", "06/10/1986");
        Homme[] hommes = {said, karim, omar, rachid, hamza};
        for (Homme h : hommes) {
            hommeService.create(h);
        }
        System.out.println("5 men saved: " + hommeService.findAll().size());

        System.out.println("\n=== 3. Creating marriages ===");
        mariageService.create(new Mariage(said, salima, date("03/09/1990"), date("31/12/2000"), 4));
        mariageService.create(new Mariage(said, fatima, date("15/06/2001"), null, 2));
        mariageService.create(new Mariage(karim, khadija, date("12/03/2001"), date("30/06/2002"), 1));
        mariageService.create(new Mariage(karim, aicha, date("20/07/2002"), date("15/04/2003"), 0));
        mariageService.create(new Mariage(karim, zineb, date("05/05/2003"), date("20/08/2004"), 1));
        mariageService.create(new Mariage(karim, meriem, date("10/09/2004"), null, 2));
        mariageService.create(new Mariage(omar, latifa, date("01/01/2005"), date("12/12/2007"), 3));
        mariageService.create(new Mariage(omar, hafsa, date("20/02/2008"), null, 1));
        mariageService.create(new Mariage(rachid, salima, date("10/10/2010"), null, 1));
        mariageService.create(new Mariage(hamza, khadija, date("05/05/2012"), null, 3));
        mariageService.create(new Mariage(rachid, samira, date("18/08/2014"), null, 0));
        for (Mariage m : mariageService.findAll()) {
            System.out.println(m);
        }

        System.out.println("\n=== 4. List of women ===");
        femmeService.afficherFemmes();

        System.out.println("\n=== 5. Oldest woman ===");
        Femme agee = femmeService.findFemmeLaPlusAgee();
        System.out.println(agee == null ? "No woman in the database"
                : agee.getNomComplet() + " born on " + agee.getDateNaissanceFormatee());

        System.out.println("\n=== 6. Wives of a man between two dates ===");
        hommeService.afficherEpousesEntreDeuxDates(said.getId(), date("01/01/1990"), date("31/12/2005"));

        System.out.println("\n=== 7. Number of children of a woman between two dates (named native query) ===");
        femmeService.afficherEnfantsEntreDeuxDates(salima.getId(), date("01/01/1990"), date("31/12/2000"));
        femmeService.afficherEnfantsEntreDeuxDates(khadija.getId(), date("01/01/2010"), date("31/12/2020"));

        System.out.println("\n=== 8. Women married at least twice (named query) ===");
        femmeService.afficherFemmesMarieesAuMoinsDeuxFois();

        System.out.println("\n=== 9. Number of men married to four women between two dates (Criteria API) ===");
        int nb = femmeService.compterHommesMariesAQuatreFemmes(date("01/01/2001"), date("31/12/2006"));
        System.out.println("Number of men married to 4 women between 01/01/2001 and 31/12/2006: " + nb);

        System.out.println("\n=== 10. Marriages of a man with details (required format) ===");
        hommeService.afficherMariages(said.getId());

        System.out.println("\n=== 11. Verifying the generic IDao CRUD ===");
        Femme temporaire = new Femme("TEST", "Temporary", date("01/01/1995"));
        System.out.println("create  : " + femmeService.create(temporaire));
        Femme chargee = femmeService.findById(temporaire.getId());
        System.out.println("findById: " + chargee);
        chargee.setNom("MODIFIED");
        System.out.println("update  : " + femmeService.update(chargee));
        System.out.println("after   : " + femmeService.findById(chargee.getId()));
        System.out.println("delete  : " + femmeService.delete(chargee));
        System.out.println("after delete : " + femmeService.findById(chargee.getId()));

        System.out.println("\n=== 12. Final database content ===");
        System.out.println("Women: " + femmeService.findAll().size()
                + " / Men: " + hommeService.findAll().size()
                + " / Marriages: " + mariageService.findAll().size());

        HibernateUtil.shutdown();
        AbandonedConnectionCleanupThread.checkedShutdown();
    }

    private static Femme femme(String nom, String prenom, String naissance) {
        Femme f = new Femme(nom, prenom, date(naissance));
        System.out.println("Woman created: " + f.getNomComplet() + " (born on " + f.getDateNaissanceFormatee() + ")");
        return f;
    }

    private static Homme homme(String nom, String prenom, String naissance) {
        Homme h = new Homme(nom, prenom, date(naissance));
        System.out.println("Man created  : " + h.getNomComplet() + " (born on " + h.getDateNaissanceFormatee() + ")");
        return h;
    }

    private static java.util.Date date(String valeur) {
        try {
            return FORMAT.parse(valeur);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid date: " + valeur, e);
        }
    }
}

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
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 * Test program for exercise 2: project management.
 */
public class TestProjets {

    private static final SimpleDateFormat FORMAT = new SimpleDateFormat("dd/MM/yyyy");

    private static final EmployeService employeService = new EmployeService();
    private static final ProjetService projetService = new ProjetService();
    private static final TacheService tacheService = new TacheService();
    private static final EmployeTacheService employeTacheService = new EmployeTacheService();

    public static void main(String[] args) {
        System.out.println("=== 1. Creating employees ===");
        Employe ahmed = new Employe("ALAMI", "Ahmed");
        Employe sara = new Employe("BENNANI", "Sara");
        Employe youssef = new Employe("CHAKIR", "Youssef");
        Employe nadia = new Employe("DAHBI", "Nadia");
        for (Employe e : new Employe[]{ahmed, sara, youssef, nadia}) {
            employeService.create(e);
            System.out.println(e);
        }

        System.out.println("\n=== 2. Creating projects ===");
        Projet web = new Projet("Refonte du site web", date("05/01/2013"), ahmed);
        Projet mobile = new Projet("Application mobile", date("20/01/2013"), sara);
        Projet migration = new Projet("Migration base de donnees", date("01/02/2013"), youssef);
        Projet stock = new Projet("Gestion de stock", date("14/01/2013"), nadia);
        for (Projet p : new Projet[]{web, mobile, migration, stock}) {
            projetService.create(p);
            System.out.println(p);
        }
        System.out.println("Projects of " + nadia.getNomComplet() + ": " + nadia.getProjets());

        System.out.println("\n=== 3. Creating tasks (planned dates + actual dates) ===");
        Tache analyseStock = tache("Analyse", "10/01/2013", "05/02/2013", "10/02/2013", "20/02/2013", 1200, stock);
        Tache developpementStock = tache("Developpement", "06/02/2013", "30/03/2013", "21/02/2013", "25/03/2013", 8500, stock);
        Tache testsStock = tache("Tests", "01/04/2013", "15/04/2013", "26/03/2013", "10/04/2013", 900, stock);

        Tache analyseWeb = tache("Analyse", "01/02/2013", "15/02/2013", "05/02/2013", "18/02/2013", 1500, web);
        Tache integrationWeb = tache("Integration", "16/02/2013", "30/03/2013", "19/02/2013", "28/03/2013", 4200, web);

        Tache conceptionMobile = tache("Conception", "10/02/2013", "28/02/2013", "11/02/2013", "01/03/2013", 2000, mobile);
        Tache developpementMobile = tache("Developpement", "01/03/2013", "30/05/2013", "02/03/2013", "28/05/2013", 12000, mobile);

        Tache auditMigration = tache("Audit", "01/03/2013", "20/03/2013", "04/03/2013", "22/03/2013", 1100, migration);
        Tache executionMigration = tache("Execution", "21/03/2013", "15/04/2013", "23/03/2013", "12/04/2013", 600, migration);

        Tache recetteStock = tache("Recette", "16/04/2013", "30/04/2013", null, null, 750, stock);

        Tache[] toutesLesTaches = {analyseStock, developpementStock, testsStock, analyseWeb, integrationWeb,
                conceptionMobile, developpementMobile, auditMigration, executionMigration, recetteStock};
        for (Tache t : toutesLesTaches) {
            tacheService.create(t);
            System.out.println(t + " -> project " + t.getProjet().getId());
        }

        System.out.println("\n=== 4. Assigning employees to tasks ===");
        EmployeTache[] affectations = {
                new EmployeTache(nadia, analyseStock, date("10/02/2013"), date("20/02/2013")),
                new EmployeTache(ahmed, analyseStock, date("10/02/2013"), date("20/02/2013")),
                new EmployeTache(sara, developpementStock, date("21/02/2013"), date("25/03/2013")),
                new EmployeTache(youssef, testsStock, date("26/03/2013"), date("10/04/2013")),
                new EmployeTache(ahmed, analyseWeb, date("05/02/2013"), date("18/02/2013")),
                new EmployeTache(sara, integrationWeb, date("19/02/2013"), date("28/03/2013")),
                new EmployeTache(youssef, conceptionMobile, date("11/02/2013"), date("01/03/2013")),
                new EmployeTache(nadia, developpementMobile, date("02/03/2013"), date("28/05/2013")),
                new EmployeTache(ahmed, auditMigration, date("04/03/2013"), date("22/03/2013")),
                new EmployeTache(sara, executionMigration, date("23/03/2013"), date("12/04/2013")),
                new EmployeTache(youssef, recetteStock, date("16/04/2013"), null)
        };
        for (EmployeTache et : affectations) {
            employeTacheService.create(et);
            System.out.println(et);
        }

        System.out.println("\n=== 5. Projects managed by an employee ===");
        employeService.afficherProjetsGeresParEmploye(nadia.getId());

        System.out.println("\n=== 6. Planned tasks of a project ===");
        System.out.println("Project: " + stock.getId() + " Name: " + stock.getNom()
                + " Start date: " + stock.getDateDebutFormatee());
        System.out.println("List of planned tasks:");
        projetService.afficherTachesPlanifiees(stock.getId());

        System.out.println("\n=== 7. Completed tasks of a project (required format) ===");
        projetService.afficherProjetAvecTachesRealisees(stock.getId());

        System.out.println("\n=== 8. Tasks completed by an employee ===");
        employeService.afficherTachesRealiseesParEmploye(sara.getId());

        System.out.println("\n=== 9. Tasks whose price is greater than 1000 DH (named query) ===");
        tacheService.afficherTachesPrixSuperieurA(1000);

        System.out.println("\n=== 10. Tasks completed between two dates (named query) ===");
        tacheService.afficherTachesRealiseesEntreDeuxDates(date("01/02/2013"), date("31/03/2013"));

        System.out.println("\n=== 11. Verifying the generic IDao CRUD ===");
        Projet temporaire = new Projet("Temporary project", date("01/06/2013"), ahmed);
        System.out.println("create  : " + projetService.create(temporaire));
        Projet charge = projetService.findById(temporaire.getId());
        System.out.println("findById: " + charge);
        charge.setNom("Renamed temporary project");
        System.out.println("update  : " + projetService.update(charge));
        System.out.println("after   : " + projetService.findById(charge.getId()));
        System.out.println("delete  : " + projetService.delete(charge));
        System.out.println("after delete : " + projetService.findById(charge.getId()));

        System.out.println("\n=== 12. Saved assignments ===");
        employeTacheService.afficherAffectations();

        System.out.println("\n=== 13. Final database content ===");
        System.out.println("Projects: " + projetService.findAll().size()
                + " / Tasks: " + tacheService.findAll().size()
                + " / Employees: " + employeService.findAll().size());

        HibernateUtil.shutdown();
        AbandonedConnectionCleanupThread.checkedShutdown();
    }

    private static java.util.Date date(String valeur) {
        try {
            return FORMAT.parse(valeur);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid date: " + valeur, e);
        }
    }

    private static Tache tache(String nom, String debutPrevu, String finPrevue,
                               String debutReel, String finReelle, double prix, Projet projet) {
        Tache t = new Tache(nom, date(debutPrevu), date(finPrevue), prix);
        t.setDateDebutReelle(debutReel == null ? null : date(debutReel));
        t.setDateFinReelle(finReelle == null ? null : date(finReelle));
        projet.addTache(t);
        return t;
    }
}

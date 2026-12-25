package ma.projet.classes;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@Entity
@Table(name = "projet")
public class Projet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String nom;

    @Temporal(TemporalType.DATE)
    private Date dateDebut;

    @ManyToOne
    @JoinColumn(name = "chef_de_projet_id")
    private Employe chefDeProjet;

    @OneToMany(mappedBy = "projet")
    private List<Tache> taches = new ArrayList<>();

    public Projet() {
    }

    public Projet(String nom, Date dateDebut) {
        this.nom = nom;
        this.dateDebut = dateDebut;
    }

    public Projet(String nom, Date dateDebut, Employe chefDeProjet) {
        this.nom = nom;
        this.dateDebut = dateDebut;
        setChefDeProjet(chefDeProjet);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Date getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(Date dateDebut) {
        this.dateDebut = dateDebut;
    }

    public Employe getChefDeProjet() {
        return chefDeProjet;
    }

    public void setChefDeProjet(Employe chefDeProjet) {
        this.chefDeProjet = chefDeProjet;
        if (chefDeProjet != null && !chefDeProjet.getProjets().contains(this)) {
            chefDeProjet.getProjets().add(this);
        }
    }

    public List<Tache> getTaches() {
        return taches;
    }

    public void setTaches(List<Tache> taches) {
        this.taches = taches;
    }

    public void addTache(Tache tache) {
        taches.add(tache);
        tache.setProjet(this);
    }

    public String getDateDebutFormatee() {
        return new SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH).format(dateDebut);
    }

    @Override
    public String toString() {
        return "Project{id=" + id + ", name='" + nom + "', startDate=" + getDateDebutFormatee() + "}";
    }
}

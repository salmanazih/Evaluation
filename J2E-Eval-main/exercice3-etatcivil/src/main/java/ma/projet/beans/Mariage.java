package ma.projet.beans;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedNativeQueries;
import javax.persistence.NamedNativeQuery;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.text.SimpleDateFormat;
import java.util.Date;

@Entity
@Table(name = "mariage")
@NamedQueries({
        @NamedQuery(name = Mariage.FEMMES_MARIEES_AU_MOINS_DEUX_FOIS,
                query = "select m.femme from Mariage m group by m.femme "
                        + "having count(m) >= :fois order by m.femme.nom")
})
@NamedNativeQueries({
        @NamedNativeQuery(name = Mariage.ENFANTS_FEMME_ENTRE_DEUX_DATES,
                query = "select coalesce(sum(m.nombre_enfants), 0) from mariage m "
                        + "where m.femme_id = :idFemme and m.date_debut between :debut and :fin")
})
public class Mariage {

    public static final String FEMMES_MARIEES_AU_MOINS_DEUX_FOIS = "Mariage.femmesMarieesAuMoinsDeuxFois";
    public static final String ENFANTS_FEMME_ENTRE_DEUX_DATES = "Mariage.enfantsFemmeEntreDeuxDates";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "homme_id")
    private Homme homme;

    @ManyToOne(optional = false)
    @JoinColumn(name = "femme_id")
    private Femme femme;

    @Temporal(TemporalType.DATE)
    @Column(name = "date_debut")
    private Date dateDebut;

    @Temporal(TemporalType.DATE)
    @Column(name = "date_fin")
    private Date dateFin;

    @Column(name = "nombre_enfants")
    private int nombreEnfants;

    public Mariage() {
    }

    public Mariage(Homme homme, Femme femme, Date dateDebut, Date dateFin, int nombreEnfants) {
        this.homme = homme;
        this.femme = femme;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.nombreEnfants = nombreEnfants;
        homme.getMariages().add(this);
        femme.getMariages().add(this);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Homme getHomme() {
        return homme;
    }

    public void setHomme(Homme homme) {
        this.homme = homme;
    }

    public Femme getFemme() {
        return femme;
    }

    public void setFemme(Femme femme) {
        this.femme = femme;
    }

    public Date getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(Date dateDebut) {
        this.dateDebut = dateDebut;
    }

    public Date getDateFin() {
        return dateFin;
    }

    public void setDateFin(Date dateFin) {
        this.dateFin = dateFin;
    }

    public int getNombreEnfants() {
        return nombreEnfants;
    }

    public void setNombreEnfants(int nombreEnfants) {
        this.nombreEnfants = nombreEnfants;
    }

    public boolean isEnCours() {
        return dateFin == null;
    }

    public String getDateDebutFormatee() {
        return formater(dateDebut);
    }

    public String getDateFinFormatee() {
        return formater(dateFin);
    }

    private String formater(Date date) {
        return date == null ? "-" : new SimpleDateFormat("dd/MM/yyyy").format(date);
    }

    @Override
    public String toString() {
        return "Marriage{husband=" + homme.getNomComplet() + ", wife=" + femme.getNomComplet()
                + ", from " + getDateDebutFormatee() + " to " + getDateFinFormatee()
                + ", children=" + nombreEnfants + "}";
    }
}

package ma.projet.classes;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Joint entity assigning an employee to a task (join table carrying data).
 */
@Entity
@Table(name = "employe_tache")
public class EmployeTache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    @ManyToOne
    @JoinColumn(name = "tache_id", nullable = false)
    private Tache tache;

    @Temporal(TemporalType.DATE)
    private Date dateDebut;

    @Temporal(TemporalType.DATE)
    private Date dateFin;

    public EmployeTache() {
    }

    public EmployeTache(Employe employe, Tache tache, Date dateDebut, Date dateFin) {
        this.employe = employe;
        this.tache = tache;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Employe getEmploye() {
        return employe;
    }

    public void setEmploye(Employe employe) {
        this.employe = employe;
        if (employe != null && !employe.getEmployeTaches().contains(this)) {
            employe.getEmployeTaches().add(this);
        }
    }

    public Tache getTache() {
        return tache;
    }

    public void setTache(Tache tache) {
        this.tache = tache;
        if (tache != null && !tache.getEmployeTaches().contains(this)) {
            tache.getEmployeTaches().add(this);
        }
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
        return "EmployeeTask{employee=" + employe.getNomComplet()
                + ", task=" + tache.getNom()
                + ", from " + getDateDebutFormatee() + " to " + getDateFinFormatee() + "}";
    }
}

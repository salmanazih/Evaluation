package ma.projet.vue;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Non-persistent view used to display "Reference / Price / Quantity"
 * as required by the assignment.
 */
public class ProduitCommande {

    private final int idCommande;
    private final Date dateCommande;
    private final String reference;
    private final double prix;
    private final int quantite;

    public ProduitCommande(int idCommande, Date dateCommande, String reference, double prix, int quantite) {
        this.idCommande = idCommande;
        this.dateCommande = dateCommande;
        this.reference = reference;
        this.prix = prix;
        this.quantite = quantite;
    }

    public int getIdCommande() {
        return idCommande;
    }

    public Date getDateCommande() {
        return dateCommande;
    }

    public String getReference() {
        return reference;
    }

    public double getPrix() {
        return prix;
    }

    public int getQuantite() {
        return quantite;
    }

    public String getDateFormatee() {
        return dateCommande == null ? "" : new SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH).format(dateCommande);
    }

    @Override
    public String toString() {
        return String.format("%-6s %-8s %s", reference, String.format("%.0f DH", prix), quantite);
    }
}

package ma.projet.classes;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "produit")
@NamedQueries({
        @NamedQuery(name = Produit.PRIX_SUPERIEUR_A,
                query = "select p from Produit p where p.prix > :seuil order by p.prix desc"),
        @NamedQuery(name = Produit.PAR_CATEGORIE,
                query = "select p from Produit p where p.categorie.id = :idCategorie order by p.reference")
})
public class Produit {

    public static final String PRIX_SUPERIEUR_A = "Produit.prixSuperieurA";
    public static final String PAR_CATEGORIE = "Produit.parCategorie";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true, length = 20)
    private String reference;

    @Column(nullable = false)
    private double prix;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    public Produit() {
    }

    public Produit(String reference, double prix) {
        this.reference = reference;
        this.prix = prix;
    }

    public Produit(String reference, double prix, Categorie categorie) {
        this(reference, prix);
        setCategorie(categorie);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
        if (categorie != null && !categorie.getProduits().contains(this)) {
            categorie.getProduits().add(this);
        }
    }

    @Override
    public String toString() {
        return "Product{id=" + id + ", reference='" + reference + "', price=" + prix
                + ", category=" + (categorie == null ? "null" : categorie.getNom()) + "}";
    }
}

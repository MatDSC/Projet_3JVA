package fr.lafabrique.pretmatos.domaine;

import jakarta.persistence.*;

@Entity
public class Materiel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    private String numeroInventaire;

    @Enumerated(EnumType.STRING)
    private Categorie categorie;

    private boolean actif;

    protected Materiel() {
        // Constructeur requis par JPA
    }

    public Materiel(String nom, String numeroInventaire,
                    Categorie categorie, boolean actif) {
        this.nom = nom;
        this.numeroInventaire = numeroInventaire;
        this.categorie = categorie;
        this.actif = actif;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getNumeroInventaire() {
        return numeroInventaire;
    }

    public void setNumeroInventaire(String numeroInventaire) {
        this.numeroInventaire = numeroInventaire;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}

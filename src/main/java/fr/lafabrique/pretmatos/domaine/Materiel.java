package fr.lafabrique.pretmatos.domaine;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Materiel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 80, message = "80 caractères maximum")
    private String nom;

    @NotBlank(message = "Le numéro d'inventaire est obligatoire")
    @Size(max = 20, message = "20 caractères maximum")
    private String numeroInventaire;

    @NotNull(message = "La catégorie est obligatoire")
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


package fr.lafabrique.pretmatos.domaine;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Le matériel est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    private Materiel materiel;

    @NotBlank(message = "Le nom de l'emprunteur est obligatoire")
    @Size(max = 80, message = "80 caractères maximum")
    private String emprunteur;

    @NotNull(message = "La date d'emprunt est obligatoire")
    private LocalDate dateEmprunt;

    @NotNull(message = "La date de retour est obligatoire")
    private LocalDate dateRetourPrevue;

    private LocalDate dateRetour;

    protected Emprunt() {
        // Constructeur requis par JPA
    }

    public Emprunt(Materiel materiel, String emprunteur, LocalDate dateEmprunt, LocalDate dateRetourPrevue, LocalDate dateRetour) {
        this.materiel = materiel;
        this.emprunteur = emprunteur;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrevue = dateRetourPrevue;
        this.dateRetour = dateRetour;
    }

    public Long getId() {
        return id;
    }

    public Materiel getMateriel() {
        return materiel;
    }

    public void setMateriel(Materiel materiel) {
        this.materiel = materiel;
    }

    public String getEmprunteur() {
        return emprunteur;
    }

    public void setEmprunteur(String emprunteur) {
        this.emprunteur = emprunteur;
    }

    public LocalDate getDateEmprunt() {
        return dateEmprunt;
    }

    public void setDateEmprunt(LocalDate dateEmprunt) {
        this.dateEmprunt = dateEmprunt;
    }

    public LocalDate getDateRetourPrevue() {
        return dateRetourPrevue;
    }

    public void setDateRetourPrevue(LocalDate dateRetourPrevue) {
        this.dateRetourPrevue = dateRetourPrevue;
    }

    public LocalDate getDateRetour() {
        return dateRetour;
    }

    public void setDateRetour(LocalDate dateRetour) {
        this.dateRetour = dateRetour;
    }
}

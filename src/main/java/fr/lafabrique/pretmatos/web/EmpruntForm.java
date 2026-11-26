package fr.lafabrique.pretmatos.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class EmpruntForm {

    @NotNull(message = "Veuillez sélectionner un matériel")
    private Long materielId;

    @NotBlank(message = "Le nom de l'emprunteur est obligatoire")
    private String emprunteur;

    @NotNull(message = "La date d'emprunt est obligatoire")
    private LocalDate dateEmprunt;

    @NotNull(message = "La date de retour prévue est obligatoire")
    private LocalDate dateRetourPrevue;

    public Long getMaterielId() {
        return materielId;
    }

    public void setMaterielId(Long materielId) {
        this.materielId = materielId;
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
}
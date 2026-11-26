package fr.lafabrique.pretmatos.api;

import java.time.LocalDate;

public record EmpruntDto(
        Long id,
        Long materielId,
        String materiel,
        String emprunteur,
        LocalDate dateEmprunt,
        LocalDate dateRetourPrevue,
        LocalDate dateRetour
) {
}
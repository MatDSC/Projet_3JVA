package fr.lafabrique.pretmatos.api;

import java.time.LocalDate;

public record EmpruntRetourDto(
        Long id,
        Long materielId,
        String materiel,
        String emprunteur,
        LocalDate dateEmprunt,
        LocalDate dateRetourPrevue,
        long joursDeRetard
) {}

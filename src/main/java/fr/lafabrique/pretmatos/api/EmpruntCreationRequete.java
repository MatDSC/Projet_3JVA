package fr.lafabrique.pretmatos.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EmpruntCreationRequete(

        @NotNull
        Long materielId,

        @NotBlank
        String emprunteur,

        @NotNull
        LocalDate dateEmprunt,

        @NotNull
        LocalDate dateRetourPrevue

) {
}
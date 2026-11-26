package fr.lafabrique.pretmatos.api;

import fr.lafabrique.pretmatos.domaine.Categorie;

public record MaterielDto(
        Long id,
        String nom,
        String numeroInventaire,
        Categorie categorie,
        boolean actif,
        boolean disponible,
        Long empruntEnCoursId
) {}

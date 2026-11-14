package fr.lafabrique.pretmatos.service;

public class NumeroInventaireDejaUtiliseException extends RuntimeException {

    public NumeroInventaireDejaUtiliseException(String numeroInventaire) {
        super("Le numéro d'inventaire est déjà utilisé : " + numeroInventaire);
    }
}

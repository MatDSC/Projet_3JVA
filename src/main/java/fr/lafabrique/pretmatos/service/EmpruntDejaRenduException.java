package fr.lafabrique.pretmatos.service;

public class EmpruntDejaRenduException extends RuntimeException {

    public EmpruntDejaRenduException(Long empruntId) {
        super("Cet emprunt a déjà été rendu : " + empruntId);
    }
}
package fr.lafabrique.pretmatos.service;

public class EmpruntIntrouvableException extends RuntimeException {

    public EmpruntIntrouvableException(Long id) {
        super("Emprunt introuvable : " + id);
    }
}
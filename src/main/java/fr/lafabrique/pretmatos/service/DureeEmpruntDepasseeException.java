package fr.lafabrique.pretmatos.service;

public class DureeEmpruntDepasseeException extends RuntimeException {

    public DureeEmpruntDepasseeException(int dureeMaxJours) {
        super("La durée maximale d'emprunt est de " + dureeMaxJours + " jours.");
    }
}

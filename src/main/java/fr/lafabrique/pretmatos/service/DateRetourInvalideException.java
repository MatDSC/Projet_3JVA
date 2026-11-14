package fr.lafabrique.pretmatos.service;

public class DateRetourInvalideException extends RuntimeException {

    public DateRetourInvalideException() {
        super("La date de retour prévue ne peut pas être avant la date d'emprunt.");
    }
}

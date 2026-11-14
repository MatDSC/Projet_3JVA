package fr.lafabrique.pretmatos.service;

public class MaterielIntrouvableException extends RuntimeException {

    public MaterielIntrouvableException(Long id) {
        super("Matériel introuvable ou réformé : " + id);
    }
}

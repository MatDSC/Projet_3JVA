package fr.lafabrique.pretmatos.service;

public class EmpruntDejaEnCoursException extends RuntimeException {

    public EmpruntDejaEnCoursException(Long materielId) {
        super("Le matériel possède déjà un emprunt en cours : " + materielId);
    }
}
package fr.lafabrique.pretmatos.service;

import fr.lafabrique.pretmatos.depot.MaterielRepository;
import fr.lafabrique.pretmatos.domaine.Materiel;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MaterielService {

    private final MaterielRepository materielRepository;

    public MaterielService(MaterielRepository materielRepository) {
        this.materielRepository = materielRepository;
    }

    public List<Materiel> listerMaterielsActifs() {
        return materielRepository.findByActifTrue();
    }

    public Materiel trouverMaterielActif(Long id) {

        return materielRepository.findById(id)
                .filter(Materiel::isActif)
                .orElseThrow(() -> new MaterielIntrouvableException(id)
                );
    }

    @Transactional
    public Materiel ajouterMateriel(Materiel materiel) {

        boolean existe = materielRepository.existsByNumeroInventaire(materiel.getNumeroInventaire());

        if (existe) {
            throw new NumeroInventaireDejaUtiliseException(materiel.getNumeroInventaire());
        }

        materiel.setActif(true);

        return materielRepository.save(materiel);
    }

    public boolean numeroInventaireExiste(String numeroInventaire) {
        return materielRepository.existsByNumeroInventaire(numeroInventaire);
    }
}

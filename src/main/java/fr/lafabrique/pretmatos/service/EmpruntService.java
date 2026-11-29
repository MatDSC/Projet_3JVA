package fr.lafabrique.pretmatos.service;

import fr.lafabrique.pretmatos.depot.EmpruntRepository;
import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.domaine.Materiel;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class EmpruntService {

    private final EmpruntRepository empruntRepository;
    private final MaterielService materielService;
    private final Clock clock;
    private final int dureeMaxJours;

    public EmpruntService(
            EmpruntRepository empruntRepository,
            MaterielService materielService,
            Clock clock,
            @Value("${pretmatos.emprunts.duree-max-jours:14}")
            int dureeMaxJours
    ) {
        this.empruntRepository = empruntRepository;
        this.materielService = materielService;
        this.clock = clock;
        this.dureeMaxJours = dureeMaxJours;
    }

    @Transactional
    public Emprunt creerEmprunt(Long materielId, String emprunteur, LocalDate dateEmprunt, LocalDate dateRetourPrevue) {

        Materiel materiel = materielService.trouverMaterielActif(materielId);

        if (dateRetourPrevue.isBefore(dateEmprunt)) {
            throw new DateRetourInvalideException();
        }

        long duree = ChronoUnit.DAYS.between(dateEmprunt, dateRetourPrevue);

        if (duree > dureeMaxJours) {
            throw new DureeEmpruntDepasseeException(dureeMaxJours);
        }

        boolean dejaEmprunte = empruntRepository.existsByMaterielIdAndDateRetourIsNull(materielId);

        if (dejaEmprunte) {
            throw new EmpruntDejaEnCoursException(materielId);
        }

        Emprunt emprunt = new Emprunt(materiel, emprunteur, dateEmprunt, dateRetourPrevue, null);

        return empruntRepository.save(emprunt);
    }

    @Transactional
    public Emprunt enregistrerRetour(Long empruntId) {
        Emprunt emprunt = empruntRepository.findByIdAvecMateriel(empruntId).orElseThrow(() -> new EmpruntIntrouvableException(empruntId));

        if (emprunt.getDateRetour() != null) {
            throw new EmpruntDejaRenduException(empruntId);
        }

        emprunt.setDateRetour(LocalDate.now(clock));

        return empruntRepository.save(emprunt);
    }

    public Optional<Emprunt> trouverEmpruntEnCours(Long materielId) {
        return empruntRepository.findByMaterielIdAndDateRetourIsNull(materielId);
    }

    public List<Emprunt> listerEmpruntsEnRetard() {
        LocalDate aujourdHui = LocalDate.now(clock);

        return empruntRepository.findByDateRetourIsNullAndDateRetourPrevueBeforeOrderByDateRetourPrevueAsc(aujourdHui);
    }

    public long calculerJoursRetard(Emprunt emprunt) {
        LocalDate aujourdHui = LocalDate.now(clock);

        return ChronoUnit.DAYS.between(emprunt.getDateRetourPrevue(), aujourdHui);
    }

    public Page<Emprunt> rechercherHistorique(String emprunteur, Pageable pageable) {

        return empruntRepository.findByEmprunteurOrderByDateEmpruntDesc(emprunteur, pageable);
    }
}

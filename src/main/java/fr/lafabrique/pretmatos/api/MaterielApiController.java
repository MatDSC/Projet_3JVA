package fr.lafabrique.pretmatos.api;

import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.domaine.Materiel;
import fr.lafabrique.pretmatos.service.EmpruntService;
import fr.lafabrique.pretmatos.service.MaterielIntrouvableException;
import fr.lafabrique.pretmatos.service.MaterielService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/materiels")
public class MaterielApiController {

    private final MaterielService materielService;
    private final EmpruntService empruntService;

    public MaterielApiController(
            MaterielService materielService,
            EmpruntService empruntService) {
        this.materielService = materielService;
        this.empruntService = empruntService;
    }

    @GetMapping
    public List<MaterielDto> lister(
            @RequestParam(required = false) Boolean disponible) {

        return materielService.listerMaterielsActifs()
                .stream()
                .map(this::convertir)
                .filter(materiel -> disponible == null || materiel.disponible() == disponible)
                .toList();
    }

    private MaterielDto convertir(Materiel materiel) {

        Optional<Emprunt> emprunt = empruntService.trouverEmpruntEnCours(materiel.getId());

        return new MaterielDto(
                materiel.getId(),
                materiel.getNom(),
                materiel.getNumeroInventaire(),
                materiel.getCategorie(),
                materiel.isActif(),
                emprunt.isEmpty(),
                emprunt.map(Emprunt::getId).orElse(null)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> consulter(@PathVariable Long id) {

        try {
            Materiel materiel = materielService.trouverMaterielActif(id);

            return ResponseEntity.ok().body(convertir(materiel));

        } catch (MaterielIntrouvableException e) {

            ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());

            probleme.setTitle("Matériel introuvable");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(probleme);
        }
    }
}
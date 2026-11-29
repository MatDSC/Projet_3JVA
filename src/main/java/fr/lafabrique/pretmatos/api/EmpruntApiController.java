package fr.lafabrique.pretmatos.api;

import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/emprunts")
public class EmpruntApiController {

    private final EmpruntService empruntService;

    public EmpruntApiController(EmpruntService empruntService) {
        this.empruntService = empruntService;
    }

    @GetMapping("/retards")
    public List<EmpruntRetourDto> retards() {

        return empruntService.listerEmpruntsEnRetard()
                .stream()
                .map(emprunt -> new EmpruntRetourDto(
                        emprunt.getId(),
                        emprunt.getMateriel().getId(),
                        emprunt.getMateriel().getNom(),
                        emprunt.getEmprunteur(),
                        emprunt.getDateEmprunt(),
                        emprunt.getDateRetourPrevue(),
                        empruntService.calculerJoursRetard(emprunt)
                ))
                .toList();
    }

    @PostMapping
    public ResponseEntity<Object> creer(
            @Valid @RequestBody EmpruntCreationRequete demande,
            BindingResult resultatValidation) {

        if (resultatValidation.hasErrors()) {

            ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                    HttpStatus.BAD_REQUEST,
                    "Certains champs sont manquants ou invalides."
            );

            probleme.setTitle("Erreur de validation");

            Map<String, String> erreurs = new LinkedHashMap<>();

            resultatValidation.getFieldErrors().forEach(erreur ->
                    erreurs.put(erreur.getField(), erreur.getDefaultMessage())
            );

            probleme.setProperty("erreurs", erreurs);

            return ResponseEntity.badRequest().body(probleme);
        }

        try {
            Emprunt emprunt = empruntService.creerEmprunt(
                    demande.materielId(),
                    demande.emprunteur(),
                    demande.dateEmprunt(),
                    demande.dateRetourPrevue()
            );

            EmpruntDto reponse = convertir(emprunt);

            URI location = URI.create("/api/emprunts/" + emprunt.getId());

            return ResponseEntity.created(location).body(reponse);

        } catch (MaterielIntrouvableException e) {

            return creerErreur(HttpStatus.NOT_FOUND, "Matériel introuvable", e.getMessage());

        } catch (EmpruntDejaEnCoursException e) {

            return creerErreur(HttpStatus.CONFLICT, "Matériel déjà emprunté", e.getMessage());

        } catch (DateRetourInvalideException | DureeEmpruntDepasseeException e) {

            return creerErreur(HttpStatus.UNPROCESSABLE_ENTITY, "Dates refusées", e.getMessage());
        }
    }

    private EmpruntDto convertir(Emprunt emprunt) {
        return new EmpruntDto(
                emprunt.getId(),
                emprunt.getMateriel().getId(),
                emprunt.getMateriel().getNom(),
                emprunt.getEmprunteur(),
                emprunt.getDateEmprunt(),
                emprunt.getDateRetourPrevue(),
                emprunt.getDateRetour()
        );
    }

    private ResponseEntity<Object> creerErreur(
            HttpStatus statut,
            String titre,
            String detail) {

        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(statut, detail);
        probleme.setTitle(titre);

        return ResponseEntity.status(statut).body(probleme);
    }

    @PostMapping("/{id}/retour")
    public ResponseEntity<Object> enregistrerRetour(@PathVariable Long id) {

        try {
            Emprunt emprunt = empruntService.enregistrerRetour(id);

            EmpruntDto reponse = convertir(emprunt);

            return ResponseEntity.ok(reponse);

        } catch (EmpruntIntrouvableException e) {

            return creerErreur(
                    HttpStatus.NOT_FOUND,
                    "Emprunt introuvable",
                    e.getMessage()
            );

        } catch (EmpruntDejaRenduException e) {

            return creerErreur(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Emprunt déjà rendu",
                    e.getMessage()
            );
        }
    }

    @GetMapping
    public ResponseEntity<Object> historique(
            @RequestParam(required = false) String emprunteur,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (emprunteur == null || emprunteur.isBlank()) {
            return creerErreur(
                    HttpStatus.BAD_REQUEST,
                    "Paramètre manquant",
                    "Le paramètre emprunteur est obligatoire."
            );
        }

        if (page < 0 || size < 1) {
            return creerErreur(
                    HttpStatus.BAD_REQUEST,
                    "Pagination invalide",
                    "La page doit être positive ou nulle et la taille supérieure à zéro."
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<Emprunt> resultats = empruntService.rechercherHistorique(
                emprunteur,
                pageable
        );

        List<EmpruntDto> contenu = resultats.getContent()
                .stream()
                .map(this::convertir)
                .toList();

        EmpruntHistoriqueDto reponse = new EmpruntHistoriqueDto(
                contenu,
                new EmpruntHistoriqueDto.PageInfo(
                        resultats.getSize(),
                        resultats.getNumber(),
                        resultats.getTotalElements(),
                        resultats.getTotalPages()
                )
        );

        return ResponseEntity.ok(reponse);
    }
}
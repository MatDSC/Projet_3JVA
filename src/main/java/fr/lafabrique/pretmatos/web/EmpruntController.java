package fr.lafabrique.pretmatos.web;

import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/emprunts")
public class EmpruntController {

    private final MaterielService materielService;
    private final EmpruntService empruntService;
    private final Clock clock;

    public EmpruntController(MaterielService materielService, EmpruntService empruntService, Clock clock) {
        this.materielService = materielService;
        this.empruntService = empruntService;
        this.clock = clock;
    }

    public record EmpruntRetardLigne(
            Emprunt emprunt,
            long joursDeRetard
    ) {}

    @GetMapping("/nouveau")
    public String nouveau(
            @RequestParam(required = false) Long materielId,
            Model model) {

        EmpruntForm form = new EmpruntForm();

        form.setMaterielId(materielId);
        form.setDateEmprunt(LocalDate.now(clock));

        model.addAttribute("empruntForm", form);
        model.addAttribute(
                "materiels",
                materielService.listerMaterielsActifs()
        );

        return "emprunts/nouveau";
    }

    @PostMapping
    public String ajouter(
            @Valid @ModelAttribute("empruntForm") EmpruntForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("materiels",
                    materielService.listerMaterielsActifs());
            return "emprunts/nouveau";
        }

        try {
            empruntService.creerEmprunt(
                    form.getMaterielId(),
                    form.getEmprunteur(),
                    form.getDateEmprunt(),
                    form.getDateRetourPrevue()
            );

            redirectAttributes.addFlashAttribute(
                    "message",
                    "L'emprunt a été enregistré avec succès."
            );

            return "redirect:/materiels";

        } catch (DateRetourInvalideException e) {

            bindingResult.reject(
                    "emprunt.dateInvalide",
                    "La date de retour doit être égale ou postérieure à la date d'emprunt."
            );

        } catch (DureeEmpruntDepasseeException e) {

            bindingResult.reject(
                    "emprunt.dureeDepassee",
                    "La durée de l'emprunt dépasse la durée maximale autorisée (14 jours max)."
            );

        } catch (EmpruntDejaEnCoursException e) {

            bindingResult.reject(
                    "emprunt.dejaEnCours",
                    "Ce matériel possède déjà un emprunt en cours."
            );
        }

        model.addAttribute("materiels",
                materielService.listerMaterielsActifs());

        System.out.println("Date emprunt : " + form.getDateEmprunt());
        System.out.println("Date retour : " + form.getDateRetourPrevue());

        return "emprunts/nouveau";
    }

    @PostMapping("/{id}/retour")
    public String enregistrerRetour(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            empruntService.enregistrerRetour(id);

            redirectAttributes.addFlashAttribute(
                    "message",
                    "Le retour du matériel a été enregistré avec succès."
            );

        } catch (EmpruntDejaRenduException e) {

            redirectAttributes.addFlashAttribute(
                    "erreur",
                    "Cet emprunt a déjà été rendu."
            );

        } catch (EmpruntIntrouvableException e) {

            redirectAttributes.addFlashAttribute(
                    "erreur",
                    "Cet emprunt n'existe pas."
            );
        }

        return "redirect:/materiels";
    }

    @GetMapping("/retards")
    public String retards(Model model) {

        List<Emprunt> emprunts = empruntService.listerEmpruntsEnRetard();

        List<EmpruntRetardLigne> lignes = emprunts.stream()
                .map(emprunt -> new EmpruntRetardLigne(
                        emprunt,
                        empruntService.calculerJoursRetard(emprunt)
                ))
                .toList();

        model.addAttribute("emprunts", lignes);

        return "emprunts/retards";
    }
}

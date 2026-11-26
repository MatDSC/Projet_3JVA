package fr.lafabrique.pretmatos.web;

import fr.lafabrique.pretmatos.domaine.Categorie;
import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.domaine.Materiel;
import fr.lafabrique.pretmatos.service.EmpruntService;
import fr.lafabrique.pretmatos.service.MaterielService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/materiels")
public class MaterielController {

    private final MaterielService materielService;
    private final EmpruntService empruntService;

    public MaterielController(
            MaterielService materielService,
            EmpruntService empruntService) {
        this.materielService = materielService;
        this.empruntService = empruntService;
    }

    @GetMapping
    public String liste(Model model) {

        List<MaterielLigne> materiels = materielService
                .listerMaterielsActifs()
                .stream()
                .map(materiel -> new MaterielLigne(materiel,empruntService
                                .trouverEmpruntEnCours(materiel.getId())
                                .orElse(null)
                ))
                .toList();

        model.addAttribute("materiels", materiels);

        return "materiels/liste";
    }

    public record MaterielLigne(
            Materiel materiel,
            Emprunt emprunt
    ) {
        public boolean disponible() {
            return emprunt == null;
        }
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {

        model.addAttribute("materielForm", new MaterielForm());
        model.addAttribute("categories", Categorie.values());

        return "materiels/nouveau";
    }

    @PostMapping
    public String ajouter(
            @Valid @ModelAttribute("materielForm") MaterielForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", Categorie.values());
            return "materiels/nouveau";
        }

        if (materielService.numeroInventaireExiste(form.getNumeroInventaire())) {
            bindingResult.rejectValue(
                    "numeroInventaire",
                    "duplicate",
                    "Ce numéro d'inventaire est déjà attribué"
            );

            model.addAttribute("categories", Categorie.values());
            return "materiels/nouveau";
        }

        Materiel materiel = new Materiel();
        materiel.setNom(form.getNom());
        materiel.setNumeroInventaire(form.getNumeroInventaire());
        materiel.setCategorie(form.getCategorie());
        materiel.setActif(true);

        materielService.ajouterMateriel(materiel);

        redirectAttributes.addFlashAttribute(
                "message",
                "Le matériel a été ajouté avec succès."
        );

        return "redirect:/materiels";
    }
}
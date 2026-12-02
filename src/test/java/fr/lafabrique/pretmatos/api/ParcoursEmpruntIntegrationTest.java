
package fr.lafabrique.pretmatos.api;

import fr.lafabrique.pretmatos.domaine.Categorie;
import fr.lafabrique.pretmatos.domaine.Materiel;
import fr.lafabrique.pretmatos.service.MaterielService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import java.time.Clock;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ParcoursEmpruntIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MaterielService materielService;

    @Autowired
    private Clock clock;

    @Test
    void parcoursCompletEmpruntEtRetour() throws Exception {

        LocalDate aujourdHui = LocalDate.now(clock);
        LocalDate retourPrevu = aujourdHui.plusDays(2);

        Materiel materiel = materielService.ajouterMateriel(
                new Materiel(
                        "Ordinateur de test",
                        "TEST-001",
                        Categorie.INFORMATIQUE,
                        true
                )
        );

        Long materielId = materiel.getId();

        String demandeEmprunt = """
                {
                    "materielId": %d,
                    "emprunteur": "Nina Roche",
                    "dateEmprunt": "%s",
                    "dateRetourPrevue": "%s"
                }
                """.formatted(materielId, aujourdHui, retourPrevu);

        String location = mockMvc.perform(post("/api/emprunts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(demandeEmprunt))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getHeader("Location");

        assertNotNull(location, "L'en-tête Location est absent");

        Long empruntId = Long.valueOf(
                location.substring(location.lastIndexOf("/") + 1)
        );

        mockMvc.perform(get("/api/materiels/{id}", materielId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible").value(false));

        mockMvc.perform(post("/api/emprunts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(demandeEmprunt))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/emprunts/{id}/retour", empruntId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dateRetour")
                        .value(aujourdHui.toString()));

        mockMvc.perform(get("/api/materiels/{id}", materielId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible").value(true));

        int statutRetour = mockMvc.perform(
                        post("/api/emprunts/{id}/retour", empruntId))
                .andReturn()
                .getResponse()
                .getStatus();

        org.junit.jupiter.api.Assertions.assertEquals(422, statutRetour);

        mockMvc.perform(post("/api/emprunts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(demandeEmprunt))
                .andExpect(status().isCreated());
    }
}

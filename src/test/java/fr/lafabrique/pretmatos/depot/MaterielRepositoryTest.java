
package fr.lafabrique.pretmatos.depot;

import fr.lafabrique.pretmatos.domaine.Categorie;
import fr.lafabrique.pretmatos.domaine.Materiel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class MaterielRepositoryTest {

    @Autowired
    private MaterielRepository materielRepository;

    @Test
    void doitEnregistrerEtRetrouverUnMateriel() {

        // GIVEN : création d'un matériel
        Materiel materiel = new Materiel(
                "Caméra Sony",
                "CAM-001",
                Categorie.VIDEO,
                true
        );

        // WHEN : enregistrement
        Materiel sauvegarde = materielRepository.save(materiel);

        // THEN : vérification
        assertThat(sauvegarde.getId()).isNotNull();
        assertThat(sauvegarde.getNom()).isEqualTo("Caméra Sony");
        assertThat(sauvegarde.getNumeroInventaire()).isEqualTo("CAM-001");
    }

    @Test
    void doitRechercherUnMaterielParNumeroInventaire() {

        // GIVEN
        Materiel materiel = new Materiel(
                "Micro Shure",
                "MIC-001",
                Categorie.AUDIO,
                true
        );

        materielRepository.save(materiel);

        // WHEN
        Optional<Materiel> resultat =
                materielRepository.findByNumeroInventaire("MIC-001");

        // THEN
        assertThat(resultat).isPresent();
        assertThat(resultat.get().getNom()).isEqualTo("Micro Shure");
    }

    @Test
    void doitVerifierExistenceNumeroInventaire() {

        // GIVEN
        Materiel materiel = new Materiel(
                "Vidéoprojecteur",
                "VP-001",
                Categorie.PROJECTION,
                true
        );

        materielRepository.save(materiel);

        // WHEN / THEN
        assertThat(
                materielRepository.existsByNumeroInventaire("VP-001")
        ).isTrue();

        assertThat(
                materielRepository.existsByNumeroInventaire("VP-999")
        ).isFalse();
    }

    @Test
    void doitRetournerUniquementLesMaterielsActifs() {

        // GIVEN
        materielRepository.save(new Materiel(
                "Caméra",
                "CAM-001",
                Categorie.VIDEO,
                true
        ));

        materielRepository.save(new Materiel(
                "Ancien projecteur",
                "VP-002",
                Categorie.PROJECTION,
                false
        ));

        // WHEN
        List<Materiel> resultat = materielRepository.findByActifTrue();

        // THEN
        assertThat(resultat).hasSize(1);
        assertThat(resultat.get(0).getNom()).isEqualTo("Caméra");
    }
}

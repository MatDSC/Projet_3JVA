
package fr.lafabrique.pretmatos.depot;

import fr.lafabrique.pretmatos.domaine.Categorie;
import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.domaine.Materiel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class EmpruntRepositoryTest {

    @Autowired
    private EmpruntRepository empruntRepository;

    @Autowired
    private MaterielRepository materielRepository;

    @Test
    void doitEnregistrerUnEmprunt() {

        Materiel materiel = materielRepository.save(
                new Materiel(
                        "Caméra Sony",
                        "CAM-001",
                        Categorie.VIDEO,
                        true
                )
        );

        Emprunt emprunt = new Emprunt(
                materiel,
                "Nina Roche",
                LocalDate.of(2026, 11, 12),
                LocalDate.of(2026, 11, 19),
                null
        );

        Emprunt resultat = empruntRepository.save(emprunt);

        assertThat(resultat.getId()).isNotNull();
        assertThat(resultat.getMateriel().getId())
                .isEqualTo(materiel.getId());
        assertThat(resultat.getDateRetour()).isNull();
    }

    @Test
    void doitDetecterUnEmpruntEnCours() {

        Materiel materiel = materielRepository.save(
                new Materiel(
                        "Micro Shure",
                        "MIC-001",
                        Categorie.AUDIO,
                        true
                )
        );

        empruntRepository.save(new Emprunt(
                materiel,
                "Nina Roche",
                LocalDate.of(2026, 11, 12),
                LocalDate.of(2026, 11, 19),
                null
        ));

        assertThat(
                empruntRepository
                        .existsByMaterielIdAndDateRetourIsNull(
                                materiel.getId()
                        )
        ).isTrue();
    }

    @Test
    void neDoitPlusDetecterUnEmpruntApresSonRetour() {

        Materiel materiel = materielRepository.save(
                new Materiel(
                        "Micro Shure",
                        "MIC-001",
                        Categorie.AUDIO,
                        true
                )
        );

        empruntRepository.save(new Emprunt(
                materiel,
                "Nina Roche",
                LocalDate.of(2026, 11, 12),
                LocalDate.of(2026, 11, 19),
                LocalDate.of(2026, 11, 15)
        ));

        assertThat(
                empruntRepository
                        .existsByMaterielIdAndDateRetourIsNull(
                                materiel.getId()
                        )
        ).isFalse();
    }
}

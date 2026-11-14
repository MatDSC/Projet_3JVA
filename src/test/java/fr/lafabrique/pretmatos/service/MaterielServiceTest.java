package fr.lafabrique.pretmatos.service;

import fr.lafabrique.pretmatos.depot.MaterielRepository;
import fr.lafabrique.pretmatos.domaine.Categorie;
import fr.lafabrique.pretmatos.domaine.Materiel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaterielServiceTest {

    @Mock
    private MaterielRepository materielRepository;

    private MaterielService materielService;

    @BeforeEach
    void setUp() {
        materielService = new MaterielService(materielRepository);
    }

    @Test
    void doitListerLesMaterielsActifs() {

        Materiel materiel = new Materiel(
                "Caméra Sony",
                "CAM-001",
                Categorie.VIDEO,
                true
        );

        when(materielRepository.findByActifTrue())
                .thenReturn(List.of(materiel));

        List<Materiel> resultat =
                materielService.listerMaterielsActifs();

        assertThat(resultat).hasSize(1);
        assertThat(resultat.get(0).getNom())
                .isEqualTo("Caméra Sony");

        verify(materielRepository).findByActifTrue();
    }

    @Test
    void doitTrouverUnMaterielActif() {

        Materiel materiel = new Materiel(
                "Caméra Sony",
                "CAM-001",
                Categorie.VIDEO,
                true
        );

        when(materielRepository.findById(1L))
                .thenReturn(Optional.of(materiel));

        Materiel resultat =
                materielService.trouverMaterielActif(1L);

        assertThat(resultat).isEqualTo(materiel);
    }

    @Test
    void doitRefuserUnMaterielReforme() {

        Materiel materiel = new Materiel(
                "Ancien projecteur",
                "VP-001",
                Categorie.PROJECTION,
                false
        );

        when(materielRepository.findById(1L))
                .thenReturn(Optional.of(materiel));

        assertThatThrownBy(() ->
                materielService.trouverMaterielActif(1L)
        )
                .isInstanceOf(MaterielIntrouvableException.class);
    }

    @Test
    void doitRefuserUnNumeroInventaireDejaUtilise() {

        Materiel materiel = new Materiel(
                "Caméra Sony",
                "CAM-001",
                Categorie.VIDEO,
                true
        );

        when(materielRepository.existsByNumeroInventaire("CAM-001"))
                .thenReturn(true);

        assertThatThrownBy(() ->
                materielService.ajouterMateriel(materiel)
        )
                .isInstanceOf(
                        NumeroInventaireDejaUtiliseException.class
                );

        verify(materielRepository, never()).save(any());
    }

    @Test
    void doitAjouterUnMaterielActif() {

        Materiel materiel = new Materiel(
                "Caméra Sony",
                "CAM-002",
                Categorie.VIDEO,
                false
        );

        when(materielRepository.existsByNumeroInventaire("CAM-002"))
                .thenReturn(false);

        when(materielRepository.save(any(Materiel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Materiel resultat =
                materielService.ajouterMateriel(materiel);

        assertThat(resultat.isActif()).isTrue();

        verify(materielRepository).save(materiel);
    }
}

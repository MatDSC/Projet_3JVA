package fr.lafabrique.pretmatos.service;

import fr.lafabrique.pretmatos.depot.EmpruntRepository;
import fr.lafabrique.pretmatos.depot.MaterielRepository;
import fr.lafabrique.pretmatos.domaine.Categorie;
import fr.lafabrique.pretmatos.domaine.Emprunt;
import fr.lafabrique.pretmatos.domaine.Materiel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmpruntServiceTest {

    @Mock
    private EmpruntRepository empruntRepository;

    @Mock
    private MaterielRepository materielRepository;

    private MaterielService materielService;
    private EmpruntService empruntService;

    private final Clock clock = Clock.fixed(
            Instant.parse("2026-11-16T10:00:00Z"),
            ZoneOffset.UTC
    );

    private final LocalDate aujourdHui =
            LocalDate.of(2026, 11, 16);

    private Materiel materiel;

    @BeforeEach
    void setUp() {

        materielService = new MaterielService(materielRepository);

        empruntService = new EmpruntService(
                empruntRepository,
                materielService,
                clock,
                14
        );

        materiel = new Materiel(
                "Caméra Sony",
                "CAM-001",
                Categorie.VIDEO,
                true
        );
    }

    @Test
    void doitRefuserUnMaterielInexistant() {
        when(materielRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                empruntService.creerEmprunt(
                        1L,
                        "Nina Roche",
                        aujourdHui,
                        aujourdHui.plusDays(7)
                )
        )
                .isInstanceOf(MaterielIntrouvableException.class);

        verifyNoInteractions(empruntRepository);
    }

    @Test
    void doitRefuserUnMaterielReforme() {
        materiel.setActif(false);

        when(materielRepository.findById(1L))
                .thenReturn(Optional.of(materiel));

        assertThatThrownBy(() ->
                empruntService.creerEmprunt(
                        1L,
                        "Nina Roche",
                        aujourdHui,
                        aujourdHui.plusDays(7)
                )
        )
                .isInstanceOf(MaterielIntrouvableException.class);

        verifyNoInteractions(empruntRepository);
    }

    @Test
    void doitRefuserUneDateRetourAnterieure() {
        when(materielRepository.findById(1L))
                .thenReturn(Optional.of(materiel));

        assertThatThrownBy(() ->
                empruntService.creerEmprunt(
                        1L,
                        "Nina Roche",
                        aujourdHui,
                        aujourdHui.minusDays(1)
                )
        )
                .isInstanceOf(DateRetourInvalideException.class);

        verify(empruntRepository, never()).save(any());
    }

    @Test
    void doitAccepterUneDureeDe14Jours() {
        when(materielRepository.findById(1L))
                .thenReturn(Optional.of(materiel));

        when(empruntRepository
                .existsByMaterielIdAndDateRetourIsNull(1L))
                .thenReturn(false);

        when(empruntRepository.save(any(Emprunt.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Emprunt resultat = empruntService.creerEmprunt(
                1L,
                "Nina Roche",
                aujourdHui,
                aujourdHui.plusDays(14)
        );

        assertThat(resultat.getDateRetourPrevue())
                .isEqualTo(aujourdHui.plusDays(14));

        verify(empruntRepository).save(any(Emprunt.class));
    }

    @Test
    void doitRefuserUneDureeDe15Jours() {
        when(materielRepository.findById(1L))
                .thenReturn(Optional.of(materiel));

        assertThatThrownBy(() ->
                empruntService.creerEmprunt(
                        1L,
                        "Nina Roche",
                        aujourdHui,
                        aujourdHui.plusDays(15)
                )
        )
                .isInstanceOf(DureeEmpruntDepasseeException.class);

        verify(empruntRepository, never()).save(any());
    }

    @Test
    void doitRefuserUnMaterielDejaEmprunte() {
        when(materielRepository.findById(1L))
                .thenReturn(Optional.of(materiel));

        when(empruntRepository
                .existsByMaterielIdAndDateRetourIsNull(1L))
                .thenReturn(true);

        assertThatThrownBy(() ->
                empruntService.creerEmprunt(
                        1L,
                        "Nina Roche",
                        aujourdHui,
                        aujourdHui.plusDays(7)
                )
        )
                .isInstanceOf(EmpruntDejaEnCoursException.class);

        verify(empruntRepository, never()).save(any());
    }

    @Test
    void doitEnregistrerLeRetourAvecLaDateFixee() {
        Emprunt emprunt = new Emprunt(
                materiel,
                "Nina Roche",
                aujourdHui.minusDays(3),
                aujourdHui.plusDays(7),
                null
        );

        when(empruntRepository.findByIdAvecMateriel(1L))
                .thenReturn(Optional.of(emprunt));

        when(empruntRepository.save(any(Emprunt.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Emprunt resultat =
                empruntService.enregistrerRetour(1L);

        assertThat(resultat.getDateRetour())
                .isEqualTo(LocalDate.of(2026, 11, 16));

        verify(empruntRepository).save(emprunt);
    }

    @Test
    void doitRefuserUnEmpruntDejaRendu() {
        Emprunt emprunt = new Emprunt(
                materiel,
                "Nina Roche",
                aujourdHui.minusDays(5),
                aujourdHui.plusDays(5),
                aujourdHui.minusDays(1)
        );

        when(empruntRepository.findByIdAvecMateriel(1L))
                .thenReturn(Optional.of(emprunt));

        assertThatThrownBy(() ->
                empruntService.enregistrerRetour(1L)
        )
                .isInstanceOf(EmpruntDejaRenduException.class);

        verify(empruntRepository, never()).save(any());
    }
}

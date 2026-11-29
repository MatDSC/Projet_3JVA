package fr.lafabrique.pretmatos.depot;

import fr.lafabrique.pretmatos.domaine.Emprunt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {

    Optional<Emprunt> findByMaterielIdAndDateRetourIsNull(Long materielId);

    boolean existsByMaterielIdAndDateRetourIsNull(Long materielId);

    @EntityGraph(attributePaths = "materiel")
    Page<Emprunt> findByEmprunteurOrderByDateEmpruntDesc(String emprunteur, Pageable pageable);

    @EntityGraph(attributePaths = "materiel")
    List<Emprunt> findByDateRetourIsNullAndDateRetourPrevueBeforeOrderByDateRetourPrevueAsc(LocalDate date);

    @EntityGraph(attributePaths = "materiel")
    @Query("SELECT e FROM Emprunt e WHERE e.id = :id")
    Optional<Emprunt> findByIdAvecMateriel(@Param("id") Long id);
}

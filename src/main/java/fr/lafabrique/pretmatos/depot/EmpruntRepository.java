package fr.lafabrique.pretmatos.depot;

import fr.lafabrique.pretmatos.domaine.Emprunt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {

    Optional<Emprunt> findByMaterielIdAndDateRetourIsNull(Long materielId);

    boolean existsByMaterielIdAndDateRetourIsNull(Long materielId);

    Page<Emprunt> findByEmprunteurOrderByDateEmpruntDesc(String emprunteur, Pageable pageable);

}

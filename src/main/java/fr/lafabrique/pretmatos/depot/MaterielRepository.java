
package fr.lafabrique.pretmatos.depot;

import fr.lafabrique.pretmatos.domaine.Materiel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaterielRepository extends JpaRepository<Materiel, Long> {

    Optional<Materiel> findByNumeroInventaire(String numeroInventaire);

    boolean existsByNumeroInventaire(String numeroInventaire);

    List<Materiel> findByActifTrue();

}

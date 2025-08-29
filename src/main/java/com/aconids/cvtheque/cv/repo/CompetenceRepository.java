package com.aconids.cvtheque.cv.repo;

import com.aconids.cvtheque.cv.model.Competence;
import com.aconids.cvtheque.cv.model.Formation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;

import java.util.List;

public interface CompetenceRepository extends JpaRepository<Competence, Long> {

    List<Competence> findByUtilisateurId(Long utilisateurId);

    List<Competence> findByUtilisateurId(Long utilisateurId, org.springframework.data.domain.Sort sort);

    Page<Competence> findByUtilisateurId(Long utilisateurId, Pageable pageable);

    boolean existsByUtilisateurIdAndTitreIgnoreCase(Long utilisateurId, String titre);

    // Charger compétence + user
    @EntityGraph(attributePaths = "utilisateur")
    Competence findWithUtilisateurById(Long id);
}

package com.aconids.cvtheque.cv.repo;

import com.aconids.cvtheque.cv.model.Experience;
import com.aconids.cvtheque.cv.model.Formation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;

import java.util.List;

public interface FormationRepository extends JpaRepository<Formation, Long> {

    // Liste des formations d’un user
    List<Formation> findByUtilisateurIdOrderByDateDebutDesc(Long utilisateurId);

    List<Formation> findByUtilisateurId(Long utilisateurId, org.springframework.data.domain.Sort sort);

    Page<Formation> findByUtilisateurId(Long utilisateurId, Pageable pageable);

    boolean existsByUtilisateurIdAndIntituleIgnoreCaseAndEcoleIgnoreCase(
            Long utilisateurId, String intitule, String ecole);

    @EntityGraph(attributePaths = "utilisateur")
    Formation findWithUtilisateurById(Long id);
}
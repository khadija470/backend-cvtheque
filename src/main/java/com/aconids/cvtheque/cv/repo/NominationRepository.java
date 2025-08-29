package com.aconids.cvtheque.cv.repo;

import com.aconids.cvtheque.cv.model.Formation;
import com.aconids.cvtheque.cv.model.Nomination;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;

import java.time.LocalDate;
import java.util.List;

public interface NominationRepository extends JpaRepository<Nomination, Long> {

    List<Nomination> findByUtilisateurId(Long utilisateurId);

    List<Nomination> findByUtilisateurIdAndDateNominationBetween(
            Long utilisateurId, LocalDate start, LocalDate end);

    List<Nomination> findByUtilisateurId(Long utilisateurId, org.springframework.data.domain.Sort sort);

    Page<Nomination> findByUtilisateurId(Long utilisateurId, Pageable pageable);

    // Charger nomination + user
    @EntityGraph(attributePaths = "utilisateur")
    Nomination findWithUtilisateurById(Long id);
}
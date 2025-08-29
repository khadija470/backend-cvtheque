package com.aconids.cvtheque.cv.repo;

import com.aconids.cvtheque.cv.model.Experience;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExperienceRepository extends JpaRepository<Experience, Long> {

    List<Experience> findByUtilisateurIdOrderByDateDebutDesc(Long utilisateurId);

    Page<Experience> findByUtilisateurId(Long utilisateurId, Pageable pageable);

    List<Experience> findByUtilisateurId(Long utilisateurId, org.springframework.data.domain.Sort sort);


    //une expérience + son user
    @EntityGraph(attributePaths = "utilisateur")
    Optional<Experience> findWithUtilisateurById(Long id);

    boolean existsByUtilisateurIdAndEntrepriseIgnoreCaseAndPosteIgnoreCaseAndDateDebut(
            Long utilisateurId, String entreprise, String poste, LocalDate dateDebut);

    // Suppression en masse des expériences d’un user
    @Modifying
    @Query("delete from Experience e where e.utilisateur.id = :utilisateurId")
    int deleteByUtilisateurId(@Param("utilisateurId") Long utilisateurId);
}

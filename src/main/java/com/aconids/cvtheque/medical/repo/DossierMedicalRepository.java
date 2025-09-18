package com.aconids.cvtheque.medical.repo;

import com.aconids.cvtheque.medical.model.DossierMedical;
import com.aconids.cvtheque.user.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;


@Repository
public interface DossierMedicalRepository extends JpaRepository<DossierMedical, Long> {

    Optional<DossierMedical> findByUtilisateur(Utilisateur utilisateur);

    boolean existsByUtilisateur(Utilisateur utilisateur);

    boolean existsDossierMedicalByTelephoneUrgence(String telephoneUrgence);

    @Query("SELECT d FROM DossierMedical d LEFT JOIN FETCH d.conditionsMedicales LEFT JOIN FETCH d.medicaments WHERE d.utilisateur.id = :idUser")
    Optional<DossierMedical> findByIdUserWithDetails(@Param("idUser") Long idUser);

    @Query("SELECT d FROM DossierMedical d LEFT JOIN FETCH d.conditionsMedicales LEFT JOIN FETCH d.medicaments WHERE d.idDossier = :id")
    Optional<DossierMedical> findByIdWithDetails(@Param("id") Long id);
}
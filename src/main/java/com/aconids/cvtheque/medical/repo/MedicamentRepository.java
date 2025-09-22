package com.aconids.cvtheque.medical.repo;

import com.aconids.cvtheque.medical.model.DossierMedical;
import com.aconids.cvtheque.medical.model.Medicament;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicamentRepository extends JpaRepository<Medicament, Long> {

    List<Medicament> findByDossierMedical(DossierMedical dossierMedical);

    @Query("SELECT m FROM Medicament m WHERE m.dossierMedical.idDossier = :idDossier AND LOWER(m.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Medicament> findByIdDossierAndDescriptionContaining(@Param("idDossier") Long idDossier, @Param("keyword") String keyword);

    @Query("SELECT COUNT(m) FROM Medicament m WHERE m.dossierMedical.idDossier = :idDossier")
    Long countByIdDossier(@Param("idDossier") Long idDossier);
}

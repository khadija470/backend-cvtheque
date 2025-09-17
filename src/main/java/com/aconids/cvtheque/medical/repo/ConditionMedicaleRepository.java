package com.aconids.cvtheque.medical.repo;

import com.aconids.cvtheque.medical.model.ConditionMedicale;
import com.aconids.cvtheque.medical.model.DossierMedical;
import com.aconids.cvtheque.medical.model.StatutCondition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;


@Repository
public interface ConditionMedicaleRepository extends JpaRepository<ConditionMedicale, Long> {

    List<ConditionMedicale> findByDossierMedical(DossierMedical dossierMedical);

//    findByIdDossierAndStatut

    List<ConditionMedicale> findByDossierMedicalAndStatutCondition(DossierMedical dossierMedical, StatutCondition statut);

    @Query("SELECT c FROM ConditionMedicale c WHERE c.dossierMedical.idDossier = :idDossier")
    List<ConditionMedicale> findConditionsMedicaleByIdDossier(@Param("idDossier") Long idDossier);

    @Query("SELECT c FROM ConditionMedicale c WHERE c.dossierMedical.idDossier = :idDossier AND c.statutCondition.id  = :idStatut")
    List<ConditionMedicale> findByIdDossierAndStatut(@Param("idDossier") Long idDossier, @Param("idStatut") Long idStatut);
    @Query("SELECT c FROM ConditionMedicale c WHERE c.dossierMedical.idDossier = :idDossier AND c.dateDerniereConsultation < :date")
    List<ConditionMedicale> findConditionsNeedingFollowUp(@Param("idDossier") Long idDossier, @Param("date") LocalDate date);

    @Query("SELECT COUNT(c) FROM ConditionMedicale c WHERE c.dossierMedical.idDossier = :idDossier AND c.statutCondition.id = :id_statut")
    Long countByIdDossierAndStatut(@Param("idDossier") Long idDossier, @Param("id_statut") Long idStatutCondition);
}

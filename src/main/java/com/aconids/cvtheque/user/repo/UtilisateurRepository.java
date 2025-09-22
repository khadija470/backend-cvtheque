package com.aconids.cvtheque.user.repo;

import com.aconids.cvtheque.user.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long>, JpaSpecificationExecutor<Utilisateur> {
    Optional<Utilisateur> findByEmail(String email);
    boolean existsByEmailIgnoreCase(String email);
    Optional<Utilisateur> findByMatricule(String matricule);
}

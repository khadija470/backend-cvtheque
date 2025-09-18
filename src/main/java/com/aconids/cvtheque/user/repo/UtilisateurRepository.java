package com.aconids.cvtheque.user.repo;

import com.aconids.cvtheque.user.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByEmail(String email);
    boolean existsByEmailIgnoreCase(String email);
    Optional<Utilisateur> findByMatricule(String matricule);
}

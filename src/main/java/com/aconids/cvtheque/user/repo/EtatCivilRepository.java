package com.aconids.cvtheque.user.repo;
import com.aconids.cvtheque.user.model.EtatCivil;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EtatCivilRepository extends JpaRepository<EtatCivil, Long> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<EtatCivil> findByCodeIgnoreCase(String code);
}

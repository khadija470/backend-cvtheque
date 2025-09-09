package com.aconids.cvtheque.user.repo;

import com.aconids.cvtheque.user.model.Service;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ServiceRepository extends JpaRepository<Service, Long> {
    Optional<Service> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCase(String code);

    List<Service> findByParentId(Long parentId);

    @EntityGraph(attributePaths = "enfants")
    @Query("select s from Service s where s.id = :id")
    Optional<Service> fetchWithChildren(@Param("id") Long id);
}

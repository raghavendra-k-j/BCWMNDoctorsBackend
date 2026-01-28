package sentia.aryamba.clinic_mgmt.modules.icdcodes.repos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.entities.IcdEntity;

import java.util.Optional;

/**
 * Code Review: COMPLETED
 */
@Repository
public interface IcdRepo extends JpaRepository<IcdEntity, Long> {

    Optional<IcdEntity> findByCodeAndIcdVersion(String code, String icdVersion);


    @Query("""
            SELECT i FROM IcdEntity i
            WHERE (:searchQuery IS NULL OR
                  LOWER(i.code) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR
                  LOWER(i.title) LIKE LOWER(CONCAT('%', :searchQuery, '%')))
              AND (:icdVersion IS NULL OR i.icdVersion = :icdVersion)
            """)
    Page<IcdEntity> search(@Param("searchQuery") String searchQuery, @Param("icdVersion") String icdVersion, Pageable pageable);
}

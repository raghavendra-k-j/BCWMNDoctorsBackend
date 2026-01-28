package sentia.aryamba.clinic_mgmt.modules.icdcodes.repos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.entities.IcdEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface IcdRepo extends JpaRepository<IcdEntity, Long> {

    Optional<IcdEntity> findByCodeAndIcdVersion(String code, String icdVersion);

    List<IcdEntity> findAllByCode(String code);

    boolean existsByCode(String code);

    @Query("""
            SELECT i FROM IcdEntity i
            WHERE (:searchQuery IS NULL OR
                  LOWER(i.code) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR
                  LOWER(i.title) LIKE LOWER(CONCAT('%', :searchQuery, '%')))
              AND (:icdVersion IS NULL OR i.icdVersion = :icdVersion)
            """)
    Page<IcdEntity> search(@Param("searchQuery") String searchQuery, @Param("icdVersion") String icdVersion, Pageable pageable);
}

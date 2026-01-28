package sentia.aryamba.clinic_mgmt.modules.icdcodes.repos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.entities.IcdEntity;

import java.util.Optional;

@Repository
public interface IcdRepo extends JpaRepository<IcdEntity, Long> {

    Optional<IcdEntity> findByIcd10Code(String icd10Code);

    boolean existsByIcd10Code(String icd10Code);

    @Query("""
            SELECT i FROM IcdEntity i
            WHERE (:searchQuery IS NULL OR
                  LOWER(i.icd10Code) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR
                  LOWER(i.description) LIKE LOWER(CONCAT('%', :searchQuery, '%')))
            """)
    Page<IcdEntity> search(@Param("searchQuery") String searchQuery, Pageable pageable);
}

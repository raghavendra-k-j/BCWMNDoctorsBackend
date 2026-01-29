package sentia.aryamba.clinic_mgmt.modules.icdcodes.repos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.constants.IcdConst;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.entities.IcdEntity;

import java.util.Optional;

/**
 * Code Review: COMPLETED
 */
@Repository
public interface IcdRepo extends JpaRepository<IcdEntity, Long> {

    /**
     * Find an ICD entity by its code and ICD version.
     * Code Review: COMPLETED
     */
    Optional<IcdEntity> findByIcdCodeAndIcdVersion(String icdCode, String icdVersion);

    /**
     * Query ICD entities by search query in code or title and ICD version with pagination.
     * Code Review: COMPLETED
     */
    @Query("""
            SELECT i FROM IcdEntity i
            WHERE (:searchQuery IS NULL OR
                  LOWER(i.icdCode) LIKE LOWER(CONCAT('%', :searchQuery, '%')) OR
                  LOWER(i.title) LIKE LOWER(CONCAT('%', :searchQuery, '%')))
              AND (i.icdVersion = :icdVersion)
            """)
    Page<IcdEntity> queryBySearchQueryAndIcdVersion(
            @Param("searchQuery") String searchQuery,
            @Param("icdVersion") String icdVersion,
            Pageable pageable
    );

    /**
     * Query ICD entities by search query in title and ICD version with pagination.
     * Code Review: COMPLETED
     */
    @Query("""
            SELECT i FROM IcdEntity i
            WHERE (:searchQuery IS NULL OR LOWER(i.title) LIKE LOWER(CONCAT('%', :searchQuery, '%')))
              AND (i.icdVersion = :icdVersion)
            """)
    Page<IcdEntity> queryBySearchQueryInTitleAndIcdVersion(
            @Param("searchQuery") String searchQuery,
            @Param("icdVersion") String icdVersion,
            Pageable pageable
    );

    /**
     * Query ICD entities by search query in code and ICD version with pagination.
     * Code Review: COMPLETED
     */
    @Query("""
            SELECT i FROM IcdEntity i
            WHERE (:searchQuery IS NULL OR LOWER(i.icdCode) LIKE LOWER(CONCAT('%', :searchQuery, '%')))
              AND (i.icdVersion = :icdVersion)
            """)
    Page<IcdEntity> queryBySearchQueryInCodeAndIcdVersion(
            @Param("searchQuery") String searchQuery,
            @Param("icdVersion") String icdVersion,
            Pageable pageable
    );

    /**
     * Search ICD entities using Full-Text Search on title and code.
     * Results are sorted by relevance score (best matches first).
     * Code Review: COMPLETED
     */
    @Query(value = "SELECT * FROM " + IcdConst.TBL_ICD_CODE + " i " +
            "WHERE MATCH(i." + IcdConst.COL_TITLE + ", i." + IcdConst.COL_CODE + ") " +
            "AGAINST(:searchQuery IN BOOLEAN MODE) " +
            "AND i." + IcdConst.COL_VERSION + " = :icdVersion " +
            "ORDER BY MATCH(i." + IcdConst.COL_TITLE + ", i." + IcdConst.COL_CODE + ") AGAINST(:searchQuery IN BOOLEAN MODE) DESC",
            nativeQuery = true)
    Page<IcdEntity> searchByFullText(@Param("searchQuery") String searchQuery,
                                     @Param("icdVersion") String icdVersion,
                                     Pageable pageable);

    /**
     * Search ICD entities using Full-Text Search on title only.
     * Results are sorted by relevance score (best matches first).
     * Code Review: COMPLETED
     */
    @Query(value = "SELECT * FROM " + IcdConst.TBL_ICD_CODE + " i " +
            "WHERE MATCH(i." + IcdConst.COL_TITLE + ") " +
            "AGAINST(:searchQuery IN BOOLEAN MODE) " +
            "AND i." + IcdConst.COL_VERSION + " = :icdVersion " +
            "ORDER BY MATCH(i." + IcdConst.COL_TITLE + ") AGAINST(:searchQuery IN BOOLEAN MODE) DESC",
            nativeQuery = true)
    Page<IcdEntity> searchByTitleFullText(@Param("searchQuery") String searchQuery,
                                          @Param("icdVersion") String icdVersion,
                                          Pageable pageable);

    /**
     * Search ICD entities using Full-Text Search on code only.
     * Results are sorted by relevance score (best matches first).
     * Code Review: COMPLETED
     */
    @Query(value = "SELECT * FROM " + IcdConst.TBL_ICD_CODE + " i " +
            "WHERE MATCH(i." + IcdConst.COL_CODE + ") " +
            "AGAINST(:searchQuery IN BOOLEAN MODE) " +
            "AND i." + IcdConst.COL_VERSION + " = :icdVersion " +
            "ORDER BY MATCH(i." + IcdConst.COL_CODE + ") AGAINST(:searchQuery IN BOOLEAN MODE) DESC",
            nativeQuery = true)
    Page<IcdEntity> searchByCodeFullText(@Param("searchQuery") String searchQuery,
                                         @Param("icdVersion") String icdVersion,
                                         Pageable pageable);
}
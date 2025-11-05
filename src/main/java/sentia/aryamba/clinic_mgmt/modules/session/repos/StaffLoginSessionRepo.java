package sentia.aryamba.clinic_mgmt.modules.session.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sentia.aryamba.clinic_mgmt.modules.session.entities.StaffLoginSessionEntity;

import java.time.LocalDateTime;

public interface StaffLoginSessionRepo extends JpaRepository<StaffLoginSessionEntity, Long> {

    @SuppressWarnings("UnusedReturnValue")
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
           UPDATE StaffLoginSessionEntity s
              SET s.isActive = false,
                  s.logoutAt = :now
            WHERE s.staffId = :staffId
              AND s.isActive = true
              AND s.logoutAt IS NULL
           """)
    int bulkDeactivateActiveSessionsForStaff(@Param("staffId") Long staffId,
                                             @Param("now") LocalDateTime now);
}

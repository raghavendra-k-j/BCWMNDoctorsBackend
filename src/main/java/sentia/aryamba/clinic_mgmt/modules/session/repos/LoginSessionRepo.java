package sentia.aryamba.clinic_mgmt.modules.session.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sentia.aryamba.clinic_mgmt.modules.session.models.LogoutReason;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;

public interface LoginSessionRepo extends JpaRepository<LoginSessionEntity, Long> {

    @SuppressWarnings("UnusedReturnValue")
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE LoginSessionEntity s
               SET s.isActive = false,
                   s.logoutAt = :now,
                   s.logoutReason = :reason
             WHERE s.userType = :userType
               AND (
                   (:userType = sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType.STAFF AND s.staffId = :userId)
                   OR (:userType = sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType.PATIENT AND s.patientId = :patientId)
               )
               AND s.isActive = true
               AND s.logoutAt IS NULL
            """)
    int bulkDeactivateActiveSessions(@Param("userType") UserType userType,
                                     @Param("userId") Long userId,
                                     @Param("patientId") String patientId,
                                     @Param("now") LocalDateTime now,
                                     @Param("reason") LogoutReason reason);
}


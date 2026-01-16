package sentia.aryamba.clinic_mgmt.modules.transcriber.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.transcriber.entities.TranscriptionLogEntity;

import java.util.List;

/**
 * Repository for transcription log entities.
 */
@Repository
public interface TranscriptionLogRepo extends JpaRepository<TranscriptionLogEntity, Long> {

    /**
     * Finds all transcription logs for a facility.
     */
    List<TranscriptionLogEntity> findByFacilityIdOrderByCreatedAtDesc(Long facilityId);

    /**
     * Finds all transcription logs for a specific user.
     */
    List<TranscriptionLogEntity> findByFacilityIdAndUserIdAndUserTypeOrderByCreatedAtDesc(
            Long facilityId, Long userId, String userType);
}

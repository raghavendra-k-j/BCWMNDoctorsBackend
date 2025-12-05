package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApptMeetingRepo extends JpaRepository<ApptMeetingEntity, Long> {
    Optional<ApptMeetingEntity> findFirstByApptId(Long apptId);

    @Query("SELECT ame FROM ApptMeetingEntity ame WHERE ame.doctorLink = ?1 OR ame.coHostLink = ?1 OR ame.patientLink = ?1 OR ame.coParticipantLink = ?1")
    List<ApptMeetingEntity> findByLinkInternal(String link, Pageable pageable);

    default Optional<ApptMeetingEntity> findByLink(String link) {
        List<ApptMeetingEntity> results = findByLinkInternal(link, Pageable.ofSize(1));
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

}

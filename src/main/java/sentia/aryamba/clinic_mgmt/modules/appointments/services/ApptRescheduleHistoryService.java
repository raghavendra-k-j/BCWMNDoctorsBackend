package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRescheduleEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.LastRescheduleInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.RescheduleHistoryItem;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.RescheduleSlotInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRescheduleRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.models.Actor;
import sentia.aryamba.clinic_mgmt.modules.commons.models.ActorReference;
import sentia.aryamba.clinic_mgmt.modules.commons.services.ActorService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentPatient;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Service for retrieving appointment reschedule history.
 */
@Service
@RequiredArgsConstructor
@Validated
public class ApptRescheduleHistoryService {

    private final ApptRescheduleRepo rescheduleRepo;
    private final ApptRepo apptRepo;
    private final ActorService actorService;
    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;
    private final ApptPersonInfoBuilder apptPersonInfoBuilder;

    /**
     * Gets the full reschedule history for an appointment.
     * Returns items ordered by rescheduledAt descending (most recent first).
     * Validates that the actor has access to this appointment.
     */
    public List<RescheduleHistoryItem> getRescheduleHistory(@NotNull CurrentActor actor, @NotNull Long apptId) {
        Long facilityId = actor.getFacilityId();

        // Fetch appointment and validate access
        ApptEntity appt = apptRepo.findByFacilityIdAndApptId(facilityId, apptId).orElse(null);
        if (appt == null) {
            throw HttpException.fromError(HttpError.notFound(ms.get(MApptMgmt.get_appt_not_found_detail)));
        }

        // Patient can only view their own appointments
        if (actor.getType().isPatient()) {
            CurrentPatient patient = (CurrentPatient) actor;
            if (!appt.getPatientId().equals(patient.getId())) {
                throw HttpException.fromError(HttpError.forbidden(ms.get(MApptMgmt.get_appt_not_found_detail)));
            }
        }

        // Staff need ONLINE_APPOINTMENTS_VIEW permission
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission((CurrentStaff) actor, Permissions.ONLINE_APPOINTMENTS_VIEW);
        }

        List<ApptRescheduleEntity> entities = rescheduleRepo.findByApptIdOrderByRescheduledAtDesc(apptId);

        // Batch load actors using ActorService (handles both staff and patients)
        Map<String, Actor> actorMap = batchLoadActors(entities);

        return entities.stream()
                .map(entity -> toRescheduleHistoryItem(entity, actorMap))
                .toList();
    }

    /**
     * Gets the last reschedule info for an appointment.
     * Returns null if the appointment has never been rescheduled.
     */
    public LastRescheduleInfo getLastRescheduleInfo(Long apptId) {
        List<ApptRescheduleEntity> entities = rescheduleRepo.findByApptIdOrderByRescheduledAtDesc(apptId);
        if (entities.isEmpty()) {
            return null;
        }

        ApptRescheduleEntity lastReschedule = entities.get(0);

        LastRescheduleInfo info = new LastRescheduleInfo();
        info.setApptRescheduleId(lastReschedule.getApptRescheduleId());
        info.setPreviousSlot(buildSlotInfo(
                lastReschedule.getPrevSlotId(),
                lastReschedule.getPrevStartsAt(),
                lastReschedule.getPrevEndsAt(),
                lastReschedule.getPrevDoctorId()
        ));
        info.setRescheduleReason(lastReschedule.getRescheduleReason());
        info.setRescheduledAt(lastReschedule.getRescheduledAt());

        return info;
    }

    // #region Helper Methods

    private Map<String, Actor> batchLoadActors(List<ApptRescheduleEntity> entities) {
        List<ActorReference> references = entities.stream()
                .filter(e -> e.getRescheduledBy() != null && e.getRescheduledByUserType() != null)
                .map(e -> ActorReference.of(e.getRescheduledByUserType(), e.getRescheduledBy()))
                .distinct()
                .toList();

        return actorService.getActors(references);
    }

    private RescheduleHistoryItem toRescheduleHistoryItem(ApptRescheduleEntity entity, Map<String, Actor> actorMap) {
        RescheduleHistoryItem item = new RescheduleHistoryItem();
        item.setApptRescheduleId(entity.getApptRescheduleId());
        item.setApptId(entity.getApptId());

        item.setPreviousSlot(buildSlotInfo(
                entity.getPrevSlotId(),
                entity.getPrevStartsAt(),
                entity.getPrevEndsAt(),
                entity.getPrevDoctorId()
        ));

        item.setNewSlot(buildSlotInfo(
                entity.getNewSlotId(),
                entity.getNewStartsAt(),
                entity.getNewEndsAt(),
                entity.getNewDoctorId()
        ));

        item.setRescheduleReason(entity.getRescheduleReason());
        item.setRescheduledBy(getActor(entity, actorMap));
        item.setRescheduledAt(entity.getRescheduledAt());

        return item;
    }

    private Actor getActor(ApptRescheduleEntity entity, Map<String, Actor> actorMap) {
        if (entity.getRescheduledBy() == null || entity.getRescheduledByUserType() == null) {
            return null;
        }
        String key = entity.getRescheduledByUserType().getValue() + ":" + entity.getRescheduledBy();
        return actorMap.get(key);
    }

    private RescheduleSlotInfo buildSlotInfo(Long slotId, LocalDateTime startsAt,
                                             LocalDateTime endsAt, Long doctorId) {
        RescheduleSlotInfo slotInfo = new RescheduleSlotInfo();
        slotInfo.setSlotId(slotId);
        slotInfo.setStartsAt(startsAt);
        slotInfo.setEndsAt(endsAt);
        slotInfo.setDoctorInfo(apptPersonInfoBuilder.buildApptDoctorInfo(doctorId));
        return slotInfo;
    }

    // #endregion
}

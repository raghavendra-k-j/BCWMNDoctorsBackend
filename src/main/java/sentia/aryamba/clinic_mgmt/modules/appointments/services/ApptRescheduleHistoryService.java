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
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentPatient;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.DoctorInfo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.List;
import java.util.Optional;

/**
 * Service for retrieving appointment reschedule history.
 */
@Service
@RequiredArgsConstructor
@Validated
public class ApptRescheduleHistoryService {

    private final ApptRescheduleRepo rescheduleRepo;
    private final ApptRepo apptRepo;
    private final DoctorRepo doctorRepo;
    private final StaffRepo staffRepo;
    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;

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
            throw HttpException.fromError(HttpError.notFound(ms.get(MApptMgmt.appt_not_found_error_detail)));
        }

        // Patient can only view their own appointments
        if (actor.getType().isPatient()) {
            CurrentPatient patient = (CurrentPatient) actor;
            if (!appt.getPatientId().equals(patient.getId())) {
                throw HttpException.fromError(HttpError.forbidden(ms.get(MApptMgmt.appt_not_found_error_detail)));
            }
        }

        // Staff need ONLINE_APPOINTMENTS_VIEW permission
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission((CurrentStaff) actor, Permissions.ONLINE_APPOINTMENTS_VIEW);
        }

        List<ApptRescheduleEntity> entities = rescheduleRepo.findByApptIdOrderByRescheduledAtDesc(apptId);
        return entities.stream()
                .map(this::toRescheduleHistoryItem)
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

        int totalCount = entities.size();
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
        info.setTotalRescheduleCount(totalCount);

        return info;
    }

    // #region Helper Methods

    private RescheduleHistoryItem toRescheduleHistoryItem(ApptRescheduleEntity entity) {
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
        item.setRescheduledBy(buildStaffActor(entity.getRescheduledBy()));
        item.setRescheduledAt(entity.getRescheduledAt());

        return item;
    }

    private RescheduleSlotInfo buildSlotInfo(Long slotId, java.time.LocalDateTime startsAt,
                                              java.time.LocalDateTime endsAt, Long doctorId) {
        RescheduleSlotInfo slotInfo = new RescheduleSlotInfo();
        slotInfo.setSlotId(slotId);
        slotInfo.setStartsAt(startsAt);
        slotInfo.setEndsAt(endsAt);
        slotInfo.setDoctorInfo(buildDoctorInfo(doctorId));
        return slotInfo;
    }

    private DoctorInfo buildDoctorInfo(Long doctorId) {
        if (doctorId == null) return null;

        Optional<DoctorEntity> doctorOpt = doctorRepo.findByStaffId(doctorId);
        Optional<StaffEntity> staffOpt = staffRepo.findById(doctorId);

        if (doctorOpt.isEmpty() && staffOpt.isEmpty()) {
            return null;
        }

        DoctorInfo info = new DoctorInfo();
        info.setDoctorId(doctorId);

        staffOpt.ifPresent(staff -> {
            info.setFirstName(staff.getFirstName());
            info.setLastName(staff.getLastName());
            info.setUsername(staff.getUsername());
            info.setEmail(staff.getEmail());
            info.setPhone(staff.getPhone());
            info.setProfilePictureUrl(staff.getProfilePictureUrl());
            info.setShowProfilePicture(staff.getShowProfilePicture());
        });

        doctorOpt.ifPresent(doctor -> {
            info.setSpecialization(doctor.getSpeciality());
            info.setYearsOfExperience(doctor.getYearsOfExperience());
        });

        return info;
    }

    private StaffActor buildStaffActor(Long staffId) {
        if (staffId == null) return null;

        Optional<StaffEntity> staffOpt = staffRepo.findById(staffId);
        if (staffOpt.isEmpty()) {
            return null;
        }

        StaffEntity staff = staffOpt.get();
        StaffActor actor = new StaffActor();
        actor.setStaffId(staff.getStaffId());
        actor.setFirstName(staff.getFirstName());
        actor.setLastName(staff.getLastName());
        actor.setEmail(staff.getEmail());
        return actor;
    }

    // #endregion
}

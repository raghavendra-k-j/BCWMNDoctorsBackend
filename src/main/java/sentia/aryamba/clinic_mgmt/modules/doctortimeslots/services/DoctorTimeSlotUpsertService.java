package sentia.aryamba.clinic_mgmt.modules.doctortimeslots.services;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorTimeslot;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorTimeslotRepository;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models.DoctorTimeSlotDetails;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models.DoctorTimeSlotReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientDetailHelper;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class DoctorTimeSlotUpsertService {

    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final TimeSlotHelperService patientHelperService;
    private final TimeSlotDetailHelper patientDetailHelper;
    private final DoctorTimeslotRepository patientRepo;

    public DoctorTimeSlotDetails cancelAppoitment(CurrentStaff actor,  Long slotId) {
        // Permission Check
        staffAccessService.checkPermission(actor, Permissions.PATIENT_DEACTIVATE);

        // Fetch Patient
        var patientEntity = patientHelperService.findByIdInScopeOrThrow(actor, slotId);

        // If already inactive, silently return patient details
        if (Boolean.FALSE.equals(patientEntity.getIsActive())) {
            return patientDetailHelper.buildSlotDetailsFromId(patientEntity.getSlotId());
        }

        // Clone old entity for audit
        DoctorTimeslot oldEntity = patientEntity.clone();

        // Deactivate
//        LocalDateTime now = LocalDateTime.now();
        patientEntity.setBookedBy(null);
        patientEntity.setBookingDate(null);
        patientEntity.setIsBooked(false);
        patientEntity.setStatus("Cancelled");
        patientEntity.setUpdatedBy(actor.getId());

        // Persist Patient
        patientEntity = patientRepo.save(patientEntity);

        // TODO: Cascade deactivation to related entities if needed

        // Audit Changes
        auditHelperService.auditUpdates(patientEntity, oldEntity, actor);

        // Build and Return Patient Details
        return patientDetailHelper.buildSlotDetailsFromId(patientEntity.getSlotId());
    }
}

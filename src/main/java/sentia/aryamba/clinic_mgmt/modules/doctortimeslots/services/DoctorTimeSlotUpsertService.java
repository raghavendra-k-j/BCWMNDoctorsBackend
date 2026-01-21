package sentia.aryamba.clinic_mgmt.modules.doctortimeslots.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorTimeslot;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorTimeslotRepository;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models.DoctorTimeSlotCancelResponse;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models.DoctorTimeSlotDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    @Transactional
    public List<DoctorTimeSlotCancelResponse> cancelAppointments(CurrentStaff actor, List<Long> slotIds) {

        staffAccessService.checkPermission(actor, Permissions.PATIENT_DEACTIVATE);

        List<DoctorTimeSlotCancelResponse> results = new ArrayList<>();

        // ---- Bulk fetch
        List<DoctorTimeslot> slots = patientRepo.findAllById(slotIds);
        Map<Long, DoctorTimeslot> slotMap = slots.stream()
                .collect(Collectors.toMap(DoctorTimeslot::getSlotId, s -> s));

        // ---- Process each requested ID
        for (Long slotId : slotIds) {

            DoctorTimeslot entity = slotMap.get(slotId);

            // 1. Slot not found
            if (entity == null) {
                results.add(new DoctorTimeSlotCancelResponse(slotId, "NOT_FOUND", null));
                continue;
            }

            // 2. Slot already cancelled or not booked
//            if (Boolean.TRUE.equals(entity.getIsBooked()))
            if(entity.getStatus() !=null && !entity.getStatus().isBlank() &&
                    (entity.getStatus().equalsIgnoreCase("Booked'") || entity.getStatus().toString().equalsIgnoreCase("Cancelled") ))
            {
                results.add(new DoctorTimeSlotCancelResponse(
                        slotId,
                        entity.getStatus() != null && entity.getStatus().equals("Cancelled")
                                ? "ALREADY_CANCELLED" : "ALREADY_BOOKED",
                        patientDetailHelper.buildSlotDetailsFromId(slotId)
                ));
                continue;
            }

            // 3. Proceed with cancellation
            DoctorTimeslot oldEntity = entity.clone();

            entity.setBookedBy(null);
            entity.setBookingDate(null);
            entity.setIsBooked(false);
            entity.setStatus("Cancelled");
            entity.setUpdatedBy(actor.getId());;

            entity = patientRepo.save(entity);

            auditHelperService.auditUpdates(entity, oldEntity, actor);

            DoctorTimeSlotDetails details = patientDetailHelper.buildSlotDetailsFromId(slotId);

            results.add(new DoctorTimeSlotCancelResponse(slotId, "SUCCESS", details));
        }

        return results;
    }


/*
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
*/
}

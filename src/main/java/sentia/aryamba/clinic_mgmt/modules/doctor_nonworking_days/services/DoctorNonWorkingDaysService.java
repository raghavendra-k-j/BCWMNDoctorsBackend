package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MDoctorNonWorkingDays;
import sentia.aryamba.clinic_mgmt.i18n.MFacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotGenerationService;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository.DoctorNonWorkingDayRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorNonWorkingDaysService {

    private final StaffAccessService staffAccessService;
    private final DocNonWorkingDaysDetailHelper docNonWorkingDaysDetailHelper;
    private final AppMessageSource ms;
    private final DoctorNonWorkingDaysHelperService doctorNonWorkingDaysHelperService;
    private final DoctorNonWorkingDayRepository doctorNonWorkingDayRepository;
    private final AuditHelperService auditHelperService;
    private final TimeSlotGenerationService timeSlotGenerationService;




    public List<DoctorNonworkingDaysDetails> getNonWorkingDaysById(CurrentStaff staff, Long doctorId) {
        staffAccessService.ensureAuthorized(staff);
        if (doctorId == null) {
            throw HttpException.badRequest(ms.get(MDoctorNonWorkingDays.doctor_id_required));
        }

        List<DoctorNonworkingDaysDetails> doctorNonworkingDaysDetailsList = docNonWorkingDaysDetailHelper.buildScopedNonWorkingDaysDetails(

                 2000L,doctorId
        );

        if (doctorNonworkingDaysDetailsList == null) {
            throw HttpException.notFound(
                    ms.get(MDoctorNonWorkingDays.get_doctor_details_failed_title),
                    ms.get(MDoctorNonWorkingDays.get_doctor_details_failed_details)
            );
        }

        return doctorNonworkingDaysDetailsList;
    }

    public List<DoctorNonworkingDaysDetails> cancelDoctorNonWorkingDay(CurrentStaff actor,Long doctorId, Long batchId) {
        // Permission Check
        staffAccessService.checkPermission(actor, Permissions.PATIENT_DEACTIVATE);
        List<DoctorNonworkingDaysDetails> doctorNonWorkingDayListUpdated = new ArrayList<>();

        // Sanitize reason
//        reason = StringUtils.trimToNull(reason);

        // Fetch Patient
        List<DoctorNonWorkingDay> doctorNonWorkingDayList = doctorNonWorkingDayRepository.findByDoctorIdAndBatchIdAndIsActiveTrue(doctorId,batchId);

        for(DoctorNonWorkingDay doctorNonWorkingDay : doctorNonWorkingDayList) {
            var patientEntity = doctorNonWorkingDay;

            // If already inactive, silently return patient details
            if (Boolean.FALSE.equals(patientEntity.getIsActive())) {
                continue;
//                return docNonWorkingDaysDetailHelper.buildPatientDetailsFromId(patientEntity.getDoctorId(), patientEntity.getBatchId(),patientEntity.getLeaveId());
            }

            if(patientEntity.getLeaveDate().isBefore(LocalDate.now()))
            {
                throw HttpException.notFound(
                        ms.get(MDoctorNonWorkingDays
                                .doctornonworkingdays_can_not_be_deleted));
            }

            // Clone old entity for audit
            DoctorNonWorkingDay oldEntity = patientEntity.clone();

            // Deactivate
            LocalDateTime now = LocalDateTime.now();
            patientEntity.setIsActive(false);
            patientEntity.setInactivatedAt(now);
//            patientEntity.setInactivatedReason(reason);
            patientEntity.setUpdatedBy(actor.getId());;

            // Persist Patient
            patientEntity = doctorNonWorkingDayRepository.save(patientEntity);

            // TODO: Cascade deactivation to related entities if needed

            // Audit Changes
            auditHelperService.auditUpdates(patientEntity, oldEntity, actor);

//        timeSlotGenerationService.inactivateDoctorTimeslots(actor,doctorNonWorkingDaysEntity.getDoctorId(),doctorNonWorkingDaysEntity.getLeaveDate(),doctorNonWorkingDaysEntity.getFromDateTime(),doctorNonWorkingDaysEntity.getToDateTime()); TODO


            // Build and Return Patient Details
            doctorNonWorkingDayListUpdated.add(docNonWorkingDaysDetailHelper.buildDoctorNonWorkingDaysFromId(patientEntity.getDoctorId(), patientEntity.getBatchId(),patientEntity.getLeaveId()));

            timeSlotGenerationService.reActivateTimeslots(actor,doctorNonWorkingDay.getFromDateTime(),doctorNonWorkingDay.getToDateTime(),doctorNonWorkingDay.getLeaveDate(),doctorNonWorkingDay.getDoctorId());

        }

        return doctorNonWorkingDayListUpdated;

    }

    public List<DoctorNonworkingDaysDetails> getNonWorkingDaysByDoctorIdAndId(CurrentStaff staff, Long doctorId,Long batchId) {
        staffAccessService.ensureAuthorized(staff);
        if (doctorId == null) {
            throw HttpException.badRequest(ms.get(MDoctorNonWorkingDays.doctor_id_required));
        }

        List<DoctorNonworkingDaysDetails> doctorNonworkingDaysDetailsList = docNonWorkingDaysDetailHelper.buildScopedNonWorkingDaysDetailsById(

                staff.getBranchId(),doctorId,batchId
        );

        if (doctorNonworkingDaysDetailsList == null) {
            throw HttpException.notFound(
                    ms.get(MDoctorNonWorkingDays.get_doctor_details_failed_title),
                    ms.get(MDoctorNonWorkingDays.get_doctor_details_failed_details)
            );
        }

        return doctorNonworkingDaysDetailsList;
    }



}

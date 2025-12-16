package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

@Service
@RequiredArgsConstructor
public class ApptHelper {

    private final ApptRepo apptRepo;
    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final PatientRepo patientRepo;
    private final AppMessageSource ms;

    public ApptEntity findById(Long apptId) {
        return apptRepo.findById(apptId).orElse(null);
    }

    public ApptEntity requiredById(Long apptId) {
        var appEntity = findById(apptId);
        if (appEntity == null) {
            throw new RuntimeException("Appointment not found with ID: " + apptId);
        }
        return appEntity;
    }

    /**
     * Fetches and validates that the doctor (staff) is active.
     * Returns error if staff not found or inactive.
     */
    public ResEither<HttpError, StaffEntity> getActiveDoctor(Long facilityId, Long doctorId) {
        StaffEntity staffEntity = staffRepo.findByFacilityIdAndStaffId(facilityId, doctorId)
                .orElseThrow(() -> new DataInConsistentException("Staff not found for doctorId: " + doctorId));

        if (!Boolean.TRUE.equals(staffEntity.getIsActive())) {
            return ResEither.error(HttpError.badRequest(ms.get(MStaffMgmt.common_staff_not_active_detail)));
        }

        // Verify this staff is actually a doctor
        @SuppressWarnings("unused")
        DoctorEntity doctorEntity = doctorRepo.findById(staffEntity.getStaffId())
                .orElseThrow(() -> new DataInConsistentException("Doctor not found for staffId: " + staffEntity.getStaffId()));

        return ResEither.value(staffEntity);
    }

    /**
     * Fetches and validates that the patient exists and is active.
     * Returns error if patient not found or inactive.
     */
    public ResEither<HttpError, PatientEntity> getActivePatient(Long facilityId, Long patientId) {
        PatientEntity patientEntity = patientRepo.findByFacilityIdAndPatientId(facilityId, patientId).orElse(null);

        if (patientEntity == null) {
            return ResEither.error(HttpError.notFound(ms.get(MPatientMgmt.common_patient_not_found_details)));
        }

        if (!Boolean.TRUE.equals(patientEntity.getIsActive())) {
            return ResEither.error(HttpError.badRequest(ms.get(MPatientMgmt.common_patient_not_active_detail)));
        }

        return ResEither.value(patientEntity);
    }

    /**
     * Fetches and validates that the patient is active.
     * Throws DataInConsistentException if patient not found (use for reschedule where patient must exist).
     * Returns error if patient is inactive.
     */
    public ResEither<HttpError, PatientEntity> getActivePatientOrThrow(Long facilityId, Long patientId) {
        PatientEntity patientEntity = patientRepo.findByFacilityIdAndPatientId(facilityId, patientId)
                .orElseThrow(() -> new DataInConsistentException("Patient not found for patientId: " + patientId));

        if (!Boolean.TRUE.equals(patientEntity.getIsActive())) {
            return ResEither.error(HttpError.badRequest(ms.get(MPatientMgmt.common_patient_not_active_detail)));
        }

        return ResEither.value(patientEntity);
    }
}

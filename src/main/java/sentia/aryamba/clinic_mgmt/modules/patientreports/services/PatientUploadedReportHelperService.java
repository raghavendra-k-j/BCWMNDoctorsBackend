package sentia.aryamba.clinic_mgmt.modules.patientreports.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.repository.PatientUploadedReportRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentPatient;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentPatient;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

@Service
@RequiredArgsConstructor
public class PatientUploadedReportHelperService {


    private final StaffActorService staffActorService;
    private final PatientUploadedReportRepository patientUploadedReportRepository;
    private final AppMessageSource ms;

    /**
     * Find patient by patientId within the scope of the current staff or return null if not found.
     */
    public PatientUploadedReport findByIdInScope(CurrentPatient CurrentPatient, Long Id) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = patientUploadedReportRepository.findById(Id);
        return entity.orElse(null);
    }

    public PatientUploadedReport findByIdInScopeOrThrow(CurrentPatient CurrentPatient, Long Id) {
        var entity = findByIdInScope(CurrentPatient, Id);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MPatientMgmt.patient_not_found_title, ms.get(MPatientMgmt.patient_not_found_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public PatientUploadedReport findActiveByIdInScopeOrThrow(CurrentPatient CurrentPatient, Long Id) {
        var entity = findByIdInScopeOrThrow(CurrentPatient, Id);
       /* if (Boolean.FALSE.equals(entity.getIsActive())) {
            HttpError error = HttpError.conflict(ms.get(MPatientMgmt.patient_inactive_title, ms.get(MPatientMgmt.patient_inactive_details)));
            throw HttpException.fromError(error);
        }*/
        return entity;
    }


    public PatientUploadedReport findActiveByIdInScopeOrThrow(Long Id) {
        var entity = patientUploadedReportRepository.findById(Id);
        return entity.orElse(null);
    }

}


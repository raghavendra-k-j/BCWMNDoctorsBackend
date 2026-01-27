package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MMedicalHistory;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository.MedicalHistoryDataRepository;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.repository.PatientUploadedReportRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentPatient;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalHistoryDataHelperService {


    private final StaffActorService staffActorService;
    private final MedicalHistoryDataRepository patientUploadedReportRepository;
    private final AppMessageSource ms;

    /**
     * Find patient by patientId within the scope of the current staff or return null if not found.
     */
    public MedicalHistoryData findByIdInScope(CurrentActor CurrentPatient, Long Id) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = patientUploadedReportRepository.findById(Id);
        return entity.orElse(null);
    }

    public MedicalHistoryData findByIdInScopeOrThrow(CurrentActor CurrentPatient, Long Id) {
        var entity = findByIdInScope(CurrentPatient, Id);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MMedicalHistory.update_patientmedicalhistory_failed_title, ms.get(MMedicalHistory.create_patientmedicalhistory_failed_title)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public MedicalHistoryData findActiveByIdInScopeOrThrow(CurrentActor CurrentPatient, Long Id) {
        var entity = findByIdInScopeOrThrow(CurrentPatient, Id);
       /* if (Boolean.FALSE.equals(entity.getIsActive())) {
            HttpError error = HttpError.conflict(ms.get(MPatientMgmt.patient_inactive_title, ms.get(MPatientMgmt.patient_inactive_details)));
            throw HttpException.fromError(error);
        }*/
        return entity;
    }


    public MedicalHistoryData findActiveByIdInScopeOrThrow(Long Id) {
        var entity = patientUploadedReportRepository.findById(Id);
        return entity.orElse(null);
    }

}
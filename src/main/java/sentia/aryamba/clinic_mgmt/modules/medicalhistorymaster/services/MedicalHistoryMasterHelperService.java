package sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MMedicalHistoryMaster;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.entity.MedicalHistoryMaster;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.repository.MedicalHistoryMasterRepoistory;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

@Service
@RequiredArgsConstructor
public class MedicalHistoryMasterHelperService {


    private final StaffActorService staffActorService;
    private final MedicalHistoryMasterRepoistory patientRepo;
    private final AppMessageSource ms;

    /**
     * Find patient by patientId within the scope of the current staff or return null if not found.
     */
    public MedicalHistoryMaster findByIdInScope(CurrentStaff currentStaff, int patientId) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = patientRepo.findById(patientId);
        return entity.orElse(null);
    }

    public MedicalHistoryMaster findByIdInScopeOrThrow(CurrentStaff currentStaff, int patientId) {
        var entity = findByIdInScope(currentStaff, patientId);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MMedicalHistoryMaster.patient_medicalhistorymaster_not_found_title, ms.get(MMedicalHistoryMaster.patient_medicalhistorymaster_not_found_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public MedicalHistoryMaster findActiveByIdInScopeOrThrow(CurrentStaff currentStaff, int patientId) {
        var entity = findByIdInScopeOrThrow(currentStaff, patientId);
        if (Boolean.FALSE.equals(entity.getIsActive())) {
            HttpError error = HttpError.conflict(ms.get(MMedicalHistoryMaster.patient_medicalhistorymaster_inactive_title, ms.get(MMedicalHistoryMaster.patient_medicalhistorymaster_inactive_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

}

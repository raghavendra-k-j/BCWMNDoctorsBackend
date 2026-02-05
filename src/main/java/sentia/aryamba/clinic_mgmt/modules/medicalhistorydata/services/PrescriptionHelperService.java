package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MMedicalHistory;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.PrescriptionDetailsRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;



@Service
@RequiredArgsConstructor
public class PrescriptionHelperService {


    private final StaffActorService staffActorService;
    private final PrescriptionDetailsRepository prescriptionDetailsRepository;
    private final AppMessageSource ms;

    /**
     * Find patient by patientId within the scope of the current staff or return null if not found.
     */
    public PrescriptionDetailsEntity findByIdInScope(CurrentActor CurrentPatient, Integer Id) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = prescriptionDetailsRepository.findById(Id);
        return entity.orElse(null);
    }

    public PrescriptionDetailsEntity findByIdInScopeOrThrow(CurrentActor CurrentPatient, Integer Id) {
        var entity = findByIdInScope(CurrentPatient, Id);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MMedicalHistory.update_patientmedicalhistory_failed_title, ms.get(MMedicalHistory.create_patientmedicalhistory_failed_title)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public PrescriptionDetailsEntity findActiveByIdInScopeOrThrow(CurrentActor CurrentPatient, Integer Id) {
        var entity = findByIdInScopeOrThrow(CurrentPatient, Id);
       /* if (Boolean.FALSE.equals(entity.getIsActive())) {
            HttpError error = HttpError.conflict(ms.get(MPatientMgmt.patient_inactive_title, ms.get(MPatientMgmt.patient_inactive_details)));
            throw HttpException.fromError(error);
        }*/
        return entity;
    }


    public PrescriptionDetailsEntity findActiveByIdInScopeOrThrow(Integer Id) {
        var entity = prescriptionDetailsRepository.findById(Id);
        return entity.orElse(null);
    }

}
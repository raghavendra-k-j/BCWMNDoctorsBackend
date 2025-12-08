package sentia.aryamba.clinic_mgmt.modules.patientvisit.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.VisitHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

@Service
@RequiredArgsConstructor
public class VisitHistoryHelperService {

//    private final StaffActorService staffActorService;
    private final VisitHistoryRepository visitHistoryRepository;
    private final AppMessageSource ms;

    /**
     * Find visit by visitid within the scope of the current staff or return null if not found.
     */
    public VisitHistoryEntity findByIdInScope(CurrentStaff currentStaff, Integer Id) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = visitHistoryRepository.findById(Id);
        return entity.orElse(null);
    }

    public VisitHistoryEntity findByIdInScopeOrThrow(CurrentStaff currentStaff, Integer Id) {
        var entity = findByIdInScope(currentStaff, Id);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MPatientMgmt.patient_not_found_title, ms.get(MPatientMgmt.patient_not_found_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public VisitHistoryEntity findActiveByIdInScopeOrThrow(CurrentStaff currentStaff, Integer Id) {
        var entity = findByIdInScopeOrThrow(currentStaff, Id);
        return entity;
    }

}

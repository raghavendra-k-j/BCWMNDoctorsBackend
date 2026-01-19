package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.VisitHeaderEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository.VisitHeaderRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.VisitHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;


    @Service
    @RequiredArgsConstructor
    public class GynaeVisitHelperService {

        //    private final StaffActorService staffActorService;
        private final VisitHeaderRepository visitHeaderRepository;
        private final AppMessageSource ms;

        /**
         * Find visit by visitid within the scope of the current staff or return null if not found.
         */
        public VisitHeaderEntity findByIdInScope(CurrentStaff currentStaff, Integer Id) {
            // TODO: validate currentStaff scope when branch logic is confirmed
            var entity = visitHeaderRepository.findByVisitHeaderId(Id);
            return entity.orElse(null);
        }

        public VisitHeaderEntity findByIdInScopeOrThrow(CurrentStaff currentStaff, Integer Id) {
            var entity = findByIdInScope(currentStaff, Id);
            if (entity == null) {
                HttpError error = HttpError.notFound(ms.get(MPatientMgmt.patient_not_found_title, ms.get(MPatientMgmt.patient_not_found_details)));
                throw HttpException.fromError(error);
            }
            return entity;
        }

        public VisitHeaderEntity findActiveByIdInScopeOrThrow(CurrentStaff currentStaff, Integer Id) {
            var entity = findByIdInScopeOrThrow(currentStaff, Id);
            return entity;
        }

    }



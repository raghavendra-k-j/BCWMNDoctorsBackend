package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.i18n.Msg;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;


/**
 * Helper class
 * Responsibilities:
 * - find patient within the scope of current staff
 */
@Service
@RequiredArgsConstructor
@Validated
public class PatientHelperService {

    private final StaffActorService staffActorService;
    private final PatientRepo patientRepo;
    private final AppMessageSource ms;

    /**
     * Find patient by patientId within the scope of the current staff or return null if not found.
     */
    public PatientEntity findByIdInScope(CurrentActor currentStaff, String patientId) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = patientRepo.findById(patientId);
        return entity.orElse(null);
    }

    public PatientEntity findByIdInScopeOrThrow(CurrentActor currentStaff, String patientId) {
        var entity = findByIdInScope(currentStaff, patientId);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MPatientMgmt.patient_not_found_title, ms.get(MPatientMgmt.patient_not_found_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public PatientEntity findActiveByIdInScopeOrThrow(CurrentActor currentStaff, String patientId) {
        var entity = findByIdInScopeOrThrow(currentStaff, patientId);
        if (Boolean.FALSE.equals(entity.getIsActive())) {
            HttpError error = HttpError.conflict(ms.get(MPatientMgmt.patient_inactive_title, ms.get(MPatientMgmt.patient_inactive_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public PatientEntity findByIdOrThrow(String patientId) {
        var entity = patientRepo.findById(patientId);
        if (entity.isEmpty()) {
            HttpError error = HttpError.notFound(ms.get(MPatientMgmt.patient_not_found_title, ms.get(MPatientMgmt.patient_not_found_details)));
            throw HttpException.fromError(error);
        }
        return entity.get();
    }

    public PatientEntity findByFacilityIdAndPatientId(Long facilityId, String patientId) {
        var entity = patientRepo.findByFacilityIdAndPatientId(facilityId, patientId);
        return entity.orElse(null);
    }

    public PatientEntity findByFacilityIdAndPatientIdOrThrow(Long facilityId, String patientId) {
        var entity = findByFacilityIdAndPatientId(facilityId, patientId);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MPatientMgmt.patient_not_found_title, ms.get(MPatientMgmt.patient_not_found_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public PatientEntity findActiveByFacilityIdAndPatientIdOrThrow(Long facilityId, String patientId) {
        var entity = findByFacilityIdAndPatientIdOrThrow(facilityId, patientId);
        if (Boolean.FALSE.equals(entity.getIsActive())) {
            HttpError error = HttpError.conflict(ms.get(MPatientMgmt.patient_inactive_title, ms.get(MPatientMgmt.patient_inactive_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public ResEither<HttpError, PatientEntity> findActiveEither(Long facilityId, String patientId) {
        return findActiveInternal(facilityId, patientId, MPatientMgmt.common_patient_not_found_details, MPatientMgmt.common_patient_not_active_detail);
    }

    /**
     * Retrieves a patient entity's record based on the current actor's context
     * If the actor is requesting their own record, a personalized error message is used.
     *
     * @param actor     The current actor context
     * @param patientId The target patient identifier
     * @return A {@link ResEither} with the entity or an appropriate error
     */
    public ResEither<HttpError, PatientEntity> findActiveEither(CurrentActor actor, String patientId) {
        if (actor.getType().isPatient() && actor.getId().equals(patientId)) {
            return findActiveSelfEither(actor.getFacilityId(), patientId);
        } else {
            return findActiveEither(actor.getFacilityId(), patientId);
        }
    }

    public ResEither<HttpError, PatientEntity> findActiveSelfEither(Long facilityId, String patientId) {
        return findActiveInternal(facilityId, patientId, MPatientMgmt.common_self_patient_not_found_details, MPatientMgmt.common_self_patient_not_active_detail);
    }

    private ResEither<HttpError, PatientEntity> findActiveInternal(Long facilityId, String patientId, Msg notFoundKey, Msg inactiveKey) {
        return patientRepo.findByFacilityIdAndPatientId(facilityId, patientId).map(entity -> {
            if (Boolean.FALSE.equals(entity.getIsActive())) {
                return ResEither.<HttpError, PatientEntity>error(HttpError.conflict(ms.get(inactiveKey)));
            }
            return ResEither.<HttpError, PatientEntity>value(entity);
        }).orElseGet(() -> ResEither.error(HttpError.notFound(ms.get(notFoundKey))));
    }


    /**
     * Relatives the patient by facility id and patient id, if not found throws {@link DataIntegrityException}
     */
    public PatientEntity getByFacilityIdAndPatientId(Long facilityId, String patientId) {
        return patientRepo.findByFacilityIdAndPatientId(facilityId, patientId).orElseThrow(() -> new DataIntegrityException("Patient not found for facilityId: " + facilityId + " and patientId: " + patientId));
    }


    //#region GetActivePatient

    /**
     * Fetches and validates that the patient exists and is active.
     * Returns error if patient not found or inactive.
     */
    public ResEither<HttpError, PatientEntity> getActivePatient(@NotNull Long facilityId, @NotNull String patientId) {
        // 1. Fetch Patient
        PatientEntity patientEntity = patientRepo.findByFacilityIdAndPatientId(facilityId, patientId).orElse(null);

        if (patientEntity == null) {
            return ResEither.error(HttpError.notFound(
                    ms.get(MPatientMgmt.common_patient_not_found_title),
                    ms.get(MPatientMgmt.common_patient_not_found_details)
            ));
        }

        // 2. Validate Active Status
        if (!Boolean.TRUE.equals(patientEntity.getIsActive())) {
            return ResEither.error(HttpError.badRequest(
                    ms.get(MPatientMgmt.common_patient_not_active_title),
                    ms.get(MPatientMgmt.common_patient_not_active_detail)
            ));
        }
        return ResEither.value(patientEntity);
    }

    public PatientEntity getPatientByIdOrThrowDataIntegrityException(@NotNull String patientId) {
        return patientRepo.findById(patientId).orElseThrow(() -> new DataIntegrityException("Patient not found for patientId: " + patientId));
    }

    /**
     * Fetches and asserts that the patient exists and is active.
     * Throws HttpException with provided errorTitle if patient not found or inactive.
     * Code Review: COMPLETED
     */
    public PatientEntity fetchAndAssertPatientActive(@NotNull Long facilityId, @NotNull String patientId, String errorTitle) {
        PatientEntity patientEntity = patientRepo.findByFacilityIdAndPatientId(facilityId, patientId).orElse(null);
        if (patientEntity == null) {
            HttpError error = HttpError.notFound(ms.get(MPatientMgmt.common_patient_not_found_details));
            throw HttpException.fromError(errorTitle, error);
        }
        if (!Boolean.TRUE.equals(patientEntity.getIsActive())) {
            HttpError error = HttpError.badRequest(ms.get(MPatientMgmt.common_patient_not_active_detail));
            throw HttpException.fromError(errorTitle, error);
        }
        return patientEntity;
    }
    //#endregion


}

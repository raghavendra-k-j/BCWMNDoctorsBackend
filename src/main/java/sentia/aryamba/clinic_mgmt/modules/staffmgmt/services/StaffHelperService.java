package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.i18n.Msg;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.Optional;

/**
 * Helper class
 * Responsibilities:
 * - find staff within the scope of current staff
 */
@Service
@RequiredArgsConstructor
@Validated
public class StaffHelperService {

    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final RoleRepo roleRepo;
    private final AppMessageSource ms;

    /**
     * Find staff by staffId within the scope of the current actor or return null if
     * not found.
     */
    public StaffEntity findByIdInScope(CurrentStaff actor, Long staffId) {
        var entity = staffRepo.findByFacilityIdAndStaffId(actor.getFacilityId(), staffId);
        return entity.orElse(null);
    }

    /**
     * Find staff by staffId within the scope of the current actor or throw
     * HttpException if not found.
     */
    public StaffEntity findByIdInScopeOrThrow(CurrentStaff actor, Long staffId) {
        var entity = findByIdInScope(actor, staffId);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MStaffMgmt.staff_not_found_title, ms.get(MStaffMgmt.staff_not_found_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    /**
     * Find active staff by staffId within the scope of the current actor or throw
     * HttpException if not found or inactive.
     */
    public StaffEntity findActiveByIdInScopeOrThrow(CurrentStaff actor, Long staffId) {
        var entity = findByIdInScopeOrThrow(actor, staffId);
        if (Boolean.FALSE.equals(entity.getIsActive())) {
            HttpError error = HttpError.conflict(ms.get(MStaffMgmt.staff_inactive_title, ms.get(MStaffMgmt.staff_inactive_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    /**
     * Retrieves a staff member's record and verifies it is active.
     * Use for administrative tasks when managing other staff records.
     * * @param facilityId The facility identifier
     *
     * @param staffId The target staff identifier
     * @return A {@link ResEither} with the entity or an objective "Staff not found" error
     */
    public ResEither<HttpError, StaffEntity> findActiveEither(Long facilityId, Long staffId) {
        return findActiveInternal(facilityId, staffId, MStaffMgmt.common_staff_not_found_details, MStaffMgmt.common_staff_not_active_detail);
    }


    /**
     * Retrieves a staff member's record based on the current actor's context
     * and verifies it is active.
     * If the actor is requesting their own record, a personalized error message is used.
     *
     * @param actor   The current actor context
     * @param staffId The target staff identifier
     * @return A {@link ResEither} with the entity or an appropriate error
     */
    public ResEither<HttpError, StaffEntity> findActiveEither(CurrentActor actor, Long staffId) {
        if (actor.getType().isStaff() && actor.getId().equals(staffId)) {
            return findActiveSelfEither(actor.getFacilityId(), staffId);
        } else {
            return findActiveEither(actor.getFacilityId(), staffId);
        }
    }


    /**
     * Retrieves the current user's own record and verifies it is active.
     * Use for self-service or security context validation for the logged-in user.
     * * @param facilityId The facility identifier
     *
     * @param staffId The user's own staff identifier
     * @return A {@link ResEither} with the entity or a personalized "Your account" error
     */
    public ResEither<HttpError, StaffEntity> findActiveSelfEither(Long facilityId, Long staffId) {
        return findActiveInternal(facilityId, staffId, MStaffMgmt.common_self_account_not_found_details, MStaffMgmt.common_self_account_not_active_detail);
    }

    /**
     * Shared logic to find staff by facility/ID and validate active status.
     */
    private ResEither<HttpError, StaffEntity> findActiveInternal(Long facilityId, Long staffId, Msg notFoundKey, Msg inactiveKey) {
        return staffRepo.findByFacilityIdAndStaffId(facilityId, staffId).map(entity -> {
            if (Boolean.FALSE.equals(entity.getIsActive())) {
                return ResEither.<HttpError, StaffEntity>error(HttpError.conflict(ms.get(inactiveKey)));
            }
            return ResEither.<HttpError, StaffEntity>value(entity);
        }).orElseGet(() -> ResEither.error(HttpError.notFound(ms.get(notFoundKey))));
    }


    /**
     * If the staff entity corresponds to a doctor role, fetch and return the associated DoctorEntity.
     * If the staff entity does not correspond to a doctor role, return null.
     * If the role or doctor entity is not found, throw DataIntegrityException.
     */
    public DoctorEntity findDoctorEntityIfDoctor(StaffEntity staffEntity) {
        var roleEntity = roleRepo.findById(staffEntity.getRoleId()).orElseThrow(() -> new DataIntegrityException("Role not found for id: " + staffEntity.getRoleId()));
        if (RoleType.DOCTOR.equals(roleEntity.getType())) {
            return doctorRepo.findById(staffEntity.getStaffId()).orElseThrow(() -> new DataIntegrityException("Doctor entity not found for staff id: " + staffEntity.getStaffId()));
        } else {
            return null;
        }
    }


    /**
     * Helper function where staff must be a doctor and return the DoctorEntity.
     * If not a doctor, throw DataIntegrityException.
     */
    public DoctorEntity requireDoctorEntityDoctor(StaffEntity staffEntity) {
        DoctorEntity doctorEntity = findDoctorEntityIfDoctor(staffEntity);
        if (doctorEntity == null) {
            throw new IllegalArgumentException("Staff with id " + staffEntity.getStaffId() + " is not a doctor.");
        }
        return doctorEntity;
    }

    /**
     * Relatives the staff by facility id and staff id, if not found throws {@link DataIntegrityException}
     */
    public StaffEntity getByFacilityIdAndStaffId(Long facilityId, Long doctorId) {
        return staffRepo.findByFacilityIdAndStaffId(facilityId, doctorId).orElseThrow(() -> new DataIntegrityException("Staff not found for facilityId: " + facilityId + " and staffId: " + doctorId));
    }


    //#region GetActiveDoctor

    /**
     * Fetches and validates that the doctor (staff) is active and valid.
     * Returns error if staff not found, inactive, or not a doctor.
     */
    public ResEither<HttpError, StaffEntity> getActiveDoctor(@NotNull Long facilityId, @NotNull Long doctorId) {
        // Fetch Staff
        Optional<StaffEntity> staffOpt = staffRepo.findByFacilityIdAndStaffId(facilityId, doctorId);
        if (staffOpt.isEmpty()) {
            return ResEither.error(HttpError.notFound(
                    ms.get(MStaffMgmt.common_staff_not_found_title),
                    ms.get(MStaffMgmt.common_staff_not_found_details)
            ));
        }

        StaffEntity staffEntity = staffOpt.get();

        // Validate Active Status
        if (!Boolean.TRUE.equals(staffEntity.getIsActive())) {
            return ResEither.error(HttpError.badRequest(
                    ms.get(MStaffMgmt.common_staff_not_active_title),
                    ms.get(MStaffMgmt.common_staff_not_active_detail)
            ));
        }

        // Verify this staff is actually a doctor
        boolean isDoctor = doctorRepo.existsById(staffEntity.getStaffId());
        if (!isDoctor) {
            return ResEither.error(HttpError.badRequest(
                    ms.get(MStaffMgmt.common_staff_not_doctor_title),
                    ms.get(MStaffMgmt.common_staff_not_doctor_detail)
            ));
        }

        return ResEither.value(staffEntity);
    }

    /**
     * Fetches and validates that the doctor (staff) exists and is a valid doctor.
     * Does NOT check active status - useful for historical data (e.g., old doctor in reschedule).
     * Returns error if staff not found or not a doctor.
     */
    public ResEither<HttpError, StaffEntity> getDoctor(@NotNull Long facilityId, @NotNull Long doctorId) {
        // Fetch Staff
        Optional<StaffEntity> staffOpt = staffRepo.findByFacilityIdAndStaffId(facilityId, doctorId);
        if (staffOpt.isEmpty()) {
            return ResEither.error(HttpError.notFound(
                    ms.get(MStaffMgmt.common_staff_not_found_title),
                    ms.get(MStaffMgmt.common_staff_not_found_details)
            ));
        }

        StaffEntity staffEntity = staffOpt.get();

        // Verify this staff is actually a doctor (no active status check)
        boolean isDoctor = doctorRepo.existsById(staffEntity.getStaffId());
        if (!isDoctor) {
            return ResEither.error(HttpError.badRequest(
                    ms.get(MStaffMgmt.common_staff_not_doctor_title),
                    ms.get(MStaffMgmt.common_staff_not_doctor_detail)
            ));
        }

        return ResEither.value(staffEntity);
    }

    /**
     * Retrieves staff by ID or throws DataIntegrityException if not found.
     * Code Review: COMPLETED
     */
    public StaffEntity getStaffByIdOrThrowDataIntegrityException(@NotNull Long staffId) {
        return staffRepo.findById(staffId).orElseThrow(() -> new DataIntegrityException("Staff not found for id: " + staffId));
    }
    //#endregion


}
package sentia.aryamba.clinic_mgmt.modules.authentication.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.utils.IdentifierUtil;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.Optional;

/**
 * Helper service for authentication operations.
 * Provides common functionality for finding users across different user types.
 */
@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class AuthHelperService {

    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;

    /**
     * Finds a user by identifier (email or phone) within a facility.
     * Returns a UserEntity if found, empty otherwise.
     *
     * @param facilityId the facility ID
     * @param userType   the user type
     * @param identifier the identifier (email or phone)
     * @return Optional containing the UserEntity if found
     */
    @Transactional(readOnly = true)
    public Optional<UserEntity> findUserByIdentifier(
            @NotNull Long facilityId,
            @NotNull UserType userType,
            @NotNull String identifier
    ) {
        if (UserType.STAFF.equals(userType)) {
            return findStaffByEmailOrPhone(facilityId, identifier).map(staff -> (UserEntity) staff);
        } else if (UserType.PATIENT.equals(userType)) {
            return findPatientByEmailOrPhone(facilityId, identifier).map(patient -> (UserEntity) patient);
        }
        throw new IllegalArgumentException("Invalid user type: " + userType);
    }

    /**
     * Finds a staff member by email or phone within facility.
     *
     * @param facilityId the facility ID
     * @param identifier the identifier (email or phone)
     * @return Optional containing the StaffEntity if found
     */
    @Transactional(readOnly = true)
    public Optional<StaffEntity> findStaffByEmailOrPhone(
            @NotNull Long facilityId,
            @NotNull String identifier
    ) {
        String id = StringUtils.trimToEmpty(identifier);
        if (IdentifierUtil.looksLikeEmail(id)) {
            return staffRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, id);
        }
        if (IdentifierUtil.looksLikePhone(id)) {
            return staffRepo.findFirstByFacilityIdAndPhone(facilityId, id);
        }
        return Optional.empty();
    }

    /**
     * Finds a patient by email or phone within facility.
     *
     * @param facilityId the facility ID
     * @param identifier the identifier (email or phone)
     * @return Optional containing the PatientEntity if found
     */
    @Transactional(readOnly = true)
    public Optional<PatientEntity> findPatientByEmailOrPhone(
            @NotNull Long facilityId,
            @NotNull String identifier
    ) {
        String id = StringUtils.trimToEmpty(identifier);

        if (IdentifierUtil.looksLikeEmail(id)) {
            return patientRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, id);
        }
        if (IdentifierUtil.looksLikePhone(id)) {
            return patientRepo.findFirstByFacilityIdAndPhone(facilityId, id);
        }
        return Optional.empty();
    }
}

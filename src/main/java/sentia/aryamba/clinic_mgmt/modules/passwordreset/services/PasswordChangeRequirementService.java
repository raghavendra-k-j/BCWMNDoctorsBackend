package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.PasswordChangeRequirement;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.Optional;
import java.util.function.Function;

/**
 * Handles logic related to determining password change requirements for staff and patients.
 */
@Service
@RequiredArgsConstructor
public class PasswordChangeRequirementService {

    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;

    public PasswordChangeRequirement getPasswordChangeRequirementForPatient(String patientId) {
        PatientEntity patient = patientRepo.findById(patientId).orElseThrow();
        return getPasswordChangeRequirementForPatient(patient);
    }

    public PasswordChangeRequirement getPasswordChangeRequirementForPatient(PatientEntity patient) {
        return determineRequirement(
                patient,
                PatientEntity::getPasswordHash,
                PatientEntity::getInitPasswordChanged
        );
    }

    public PasswordChangeRequirement getPasswordChangeRequirementForStaff(Long staffId) {
        StaffEntity staff = staffRepo.findById(staffId).orElseThrow();
        return getPasswordChangeRequirementForStaff(staff);
    }

    public PasswordChangeRequirement getPasswordChangeRequirementForStaff(StaffEntity staff) {
        return determineRequirement(
                staff,
                StaffEntity::getPasswordHash,
                StaffEntity::getInitPasswordChanged
        );
    }

    private <T> PasswordChangeRequirement determineRequirement(T entity, Function<T, String> passwordHashGetter, Function<T, Boolean> initPasswordChangedGetter) {
        if (!Boolean.TRUE.equals(initPasswordChangedGetter.apply(entity))) {
            // Initial password not changed, require change on first login
            return PasswordChangeRequirement.FIRST_LOGIN;
        }
        if (StringUtils.isBlank(passwordHashGetter.apply(entity))) {
            // No password set, require change due to security concern
            return PasswordChangeRequirement.SECURITY_CONCERN;
        }
        return PasswordChangeRequirement.NONE;
    }
}

package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.PasswordChangeRequirement;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

@Service
@RequiredArgsConstructor
public class PasswordChangeRequirementService {

    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;

    public PasswordChangeRequirement getPasswordChangeRequirementForPatient(Long patientId) {
        PatientEntity patientEntity = patientRepo.findById(patientId).orElseThrow();
        if (StringUtils.isBlank(patientEntity.getPasswordHash())) {
            return PasswordChangeRequirement.SECURITY_CONCERN;
        }
        if (!Boolean.TRUE.equals(patientEntity.getInitPasswordChanged())) {
            return PasswordChangeRequirement.FIRST_LOGIN;
        }
        return PasswordChangeRequirement.NONE;
    }

    public PasswordChangeRequirement getPasswordChangeRequirementForStaff(Long staffId) {
        StaffEntity staffEntity = staffRepo.findById(staffId).orElseThrow();
        if (StringUtils.isBlank(staffEntity.getPasswordHash())) {
            return PasswordChangeRequirement.SECURITY_CONCERN;
        }
        if (!Boolean.TRUE.equals(staffEntity.getInitPasswordChanged())) {
            return PasswordChangeRequirement.FIRST_LOGIN;
        }
        return PasswordChangeRequirement.NONE;
    }

}

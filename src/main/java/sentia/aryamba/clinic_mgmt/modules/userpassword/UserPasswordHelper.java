package sentia.aryamba.clinic_mgmt.modules.userpassword;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.services.IdentityAccessConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class UserPasswordHelper {

    private final UserPasswordRepo userPasswordRepo;
    private final IdentityAccessConfigHelper identityAccessConfigHelper;
    private final UIDService uidService;

    public UserPasswordEntity createToken(@NotNull UserType userType, @NotNull Long facilityId, Long staffId, Long patientId) {
        int expiryMinutes = identityAccessConfigHelper.getFirstTimePasswordExpiryMinutes(facilityId);

        // Validate that exactly one ID is provided based on userType
        Assert.isTrue(
                (userType == UserType.STAFF && staffId != null && patientId == null) ||
                        (userType == UserType.PATIENT && patientId != null && staffId == null),
                "For STAFF userType, only staffId must be provided; for PATIENT userType, only patientId must be provided.");

        UserPasswordEntity userPassword = new UserPasswordEntity();
        userPassword.setUserType(userType);
        userPassword.setStaffId(staffId);
        userPassword.setPatientId(patientId);
        userPassword.setPasswordType(PasswordType.TOKEN);
        String generatedToken = uidService.generateUID();
        userPassword.setPassword(generatedToken);
        userPassword.setExpiresAt(LocalDateTime.now().plusMinutes(expiryMinutes));

        return userPasswordRepo.save(userPassword);
    }
}
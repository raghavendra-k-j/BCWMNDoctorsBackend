package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.ChannelType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

@Data
@Getter
@Setter
@NoArgsConstructor
public class VerificationEntityPrerequisite {
    String otp;
    String recipient;
    ChannelType channelType;
    UserType userType;
    Long StaffId;
    String patientId;
    RequestMetadata metadata;
    Long facilityId;
}

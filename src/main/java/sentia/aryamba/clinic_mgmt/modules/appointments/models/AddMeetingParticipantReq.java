package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;

import sentia.aryamba.clinic_mgmt.modules.appointments.constants.MeetingParticipantConst;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AddMeetingParticipantReq {
    @NotBlank
    @TrimmedSize(max = MeetingParticipantConst.MAX_LEN_GUEST_NAME)
    private String guestName;
}

package sentia.aryamba.clinic_mgmt.modules.meeting.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ZoomTokenReq {

    @NotNull
    private ZoomRoleType roleType;

    @NotBlank
    private String sessionId;

    @NotNull
    private LocalDateTime exp;

    @NotNull
    private String userIdentity;
}

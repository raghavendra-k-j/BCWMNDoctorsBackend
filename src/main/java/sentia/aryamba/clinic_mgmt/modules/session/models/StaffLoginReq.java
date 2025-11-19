package sentia.aryamba.clinic_mgmt.modules.session.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StaffLoginReq {

    @NotNull
    private Long facilityId;

    @NotNull
    private Long branchId;

    @NotBlank
    private String identifier;

    @NotBlank
    private String password;
}
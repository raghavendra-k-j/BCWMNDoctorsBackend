package sentia.aryamba.clinic_mgmt.modules.commons.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DeactivateEntityReq {

    @NotBlank
    @Size(max = EntityConst.INACTIVE_REASON_MAX_LEN)
    private String reason;
}

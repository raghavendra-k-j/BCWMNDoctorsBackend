package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptCompleteReq {

    @JsonIgnore
    private Long apptId;

    private Long visitId;

    private boolean forceEnd = false;
}

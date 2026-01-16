package sentia.aryamba.clinic_mgmt.modules.slotmgmt.specs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedReq;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Setter
public class QueryDoctorSlotsSpecs extends PagedReq {
    private Long facilityId;
    private String searchQuery;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
}

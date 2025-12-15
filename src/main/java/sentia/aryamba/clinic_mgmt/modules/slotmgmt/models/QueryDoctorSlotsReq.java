package sentia.aryamba.clinic_mgmt.modules.slotmgmt.models;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SearchablePagedReq;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class QueryDoctorSlotsReq extends SearchablePagedReq {
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private Boolean isReschedule;
}
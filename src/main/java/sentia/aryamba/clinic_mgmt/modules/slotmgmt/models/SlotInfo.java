package sentia.aryamba.clinic_mgmt.modules.slotmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.SlotStatus;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SlotInfo {
    private Long slotId;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private SlotStatus status;
}

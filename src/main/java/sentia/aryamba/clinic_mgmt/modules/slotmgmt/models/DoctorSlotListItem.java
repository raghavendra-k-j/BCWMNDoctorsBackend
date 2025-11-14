package sentia.aryamba.clinic_mgmt.modules.slotmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DoctorSlotListItem {
    private DoctorInfo doctor;
    private List<SlotInfo> slots;
}

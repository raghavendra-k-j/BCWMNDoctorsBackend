package sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoctorTimeSlotCancelResponse {

    private Long slotId;
    private String status;      // SUCCESS / NOT_FOUND / ALREADY_CANCELLED / NOT_BOOKED
    private DoctorTimeSlotDetails details;
}

package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;

/**
 * DTO representing the result of an appointment confirmation
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptConfirmResultDto {
    private ApptEntity apptEntity;
    private ApptPaymentEntity apptPaymentEntity;
    private ApptMeetingDto apptMeetingDto;
    private DoctorSlotEntity doctorSlotEntity;
}

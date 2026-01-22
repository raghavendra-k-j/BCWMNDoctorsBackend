package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.DoctorInfo;

import java.time.LocalDateTime;

/**
 * Slot information for reschedule history display.
 * Contains slot timing and embedded doctor info.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RescheduleSlotInfo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long slotId;

    private LocalDateTime startsAt;
    private LocalDateTime endsAt;

    private ApptDoctorInfo doctorInfo;
}

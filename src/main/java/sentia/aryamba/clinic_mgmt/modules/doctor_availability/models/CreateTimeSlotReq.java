package sentia.aryamba.clinic_mgmt.modules.doctor_availability.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CreateTimeSlotReq {
    private Long doctorId;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
}

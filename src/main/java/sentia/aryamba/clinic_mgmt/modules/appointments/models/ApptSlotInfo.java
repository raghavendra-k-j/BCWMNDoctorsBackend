package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * DTO representing appointment slot information
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptSlotInfo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long slotId;

    private LocalDateTime startsAt;
    private LocalDateTime endsAt;

    private LocalDateTime holdExpiresAt;
    private Boolean isHoldExpired;
}

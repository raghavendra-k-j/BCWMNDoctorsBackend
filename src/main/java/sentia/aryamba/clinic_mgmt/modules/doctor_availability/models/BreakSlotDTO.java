package sentia.aryamba.clinic_mgmt.modules.doctor_availability.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BreakSlotDTO {
    private String day;
    private LocalTime start;
    private LocalTime end;
    private String label;
}
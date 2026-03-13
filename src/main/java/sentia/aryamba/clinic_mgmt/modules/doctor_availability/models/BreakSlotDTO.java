package sentia.aryamba.clinic_mgmt.modules.doctor_availability.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BreakSlotDTO {
    private String day;
    private String start;
    private String end;
    private String label;
}
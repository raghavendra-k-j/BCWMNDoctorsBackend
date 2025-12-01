package sentia.aryamba.clinic_mgmt.modules.doctor_availability.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BreakSlotDTO {
    private String day;
    private String start;
    private String end;
}
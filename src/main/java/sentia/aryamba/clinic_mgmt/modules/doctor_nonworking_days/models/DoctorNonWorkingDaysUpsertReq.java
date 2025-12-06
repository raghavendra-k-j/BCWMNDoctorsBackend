package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DoctorNonWorkingDaysUpsertReq {


    private Long doctorNonworkingDaysId;
    private Long doctorId;
    private Long batchId;
    private LocalDate leaveFromDate;
    private LocalDate leaveToDate;
    private LocalDate leaveDate;
    private LocalTime fromTime;
    private LocalTime toTime;
    private String description;
    private String reason;

}

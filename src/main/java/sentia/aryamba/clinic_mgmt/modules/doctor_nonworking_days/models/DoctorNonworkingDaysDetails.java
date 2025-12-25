package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models;

import lombok.Getter;
import lombok.Setter;

import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;

@Getter
@Setter
public class DoctorNonworkingDaysDetails {

    private Long leaveId;
    private Long branchId;
    private Long batchId;
//    private Long doctorNonworkingDaysId;
    private Long doctorId;
    private LocalDate leaveDate;
    private LocalTime fromTime;
    private LocalTime toTime;
    private String description;
    private String reason;

    private LocalDate fromDate;
    private LocalDate toDate;
    private Boolean fullDay;
}

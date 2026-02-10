package sentia.aryamba.clinic_mgmt.modules.patientreports.projs;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MedicalRecordListItemProj {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long patientUploadedReportId;

    private Long appointmentId;
    private LocalDateTime reportDoneAt;
    private String reportDoneLocation;
    private String reportDoneFacilityName;
    private String reportType;
    private String reportOriginalName;
    private LocalDateTime createdAt;
    private String reportUrl;
}

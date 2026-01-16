package sentia.aryamba.clinic_mgmt.modules.doctormgnt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DoctorConsultationFeeDetails {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorConsultationFeeId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long appointmentTypeId;

    private BigDecimal feeAmount;

    private BigDecimal minAmount;

    private BigDecimal maxAmount;

    private LocalDateTime createdAt;

    private StaffActor creator;

    private LocalDateTime updatedAt;

    private StaffActor updater;
}

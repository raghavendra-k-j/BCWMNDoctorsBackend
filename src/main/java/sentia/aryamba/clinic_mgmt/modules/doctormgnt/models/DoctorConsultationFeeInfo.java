package sentia.aryamba.clinic_mgmt.modules.doctormgnt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DoctorConsultationFeeInfo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorConsultationFeeId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long apptTypeId;

    private BigDecimal feeAmount;

    private BigDecimal minAmount;

    private BigDecimal maxAmount;
}

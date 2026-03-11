package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.HumanReviewReason;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptPaymentInfo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long apptPaymentId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long apptId;

    private ApptPaymentStatus status;

    private BigDecimal totalAmount;
    private BigDecimal pgFee;
    private BigDecimal netAmount;

    private Boolean isPaymentReceived;
    private Boolean isPaymentApproved;
    private Boolean isPaymentReceivedPostCancel;

    private String pgOrderId;
    private String pgPaymentId;
    private LocalDateTime lastPgSyncedAt;
    private LocalDateTime paidAt;
    private Boolean needsHumanReview;
    private HumanReviewReason humanReviewReason;

    private ApptRefundInfo refundInfo;
    private LocalDateTime updatedAt;
}

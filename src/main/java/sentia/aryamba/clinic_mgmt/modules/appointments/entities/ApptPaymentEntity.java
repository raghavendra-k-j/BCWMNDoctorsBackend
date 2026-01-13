package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptPaymentConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserTypeConverter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = ApptPaymentConst.TBL_APPT_PAYMENT)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ApptPaymentEntity implements AuditTrackable<ApptPaymentEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ApptPaymentConst.COL_APPT_PAYMENT_ID)
    private Long apptPaymentId;

    @Column(name = ApptPaymentConst.COL_APPT_ID)
    private Long apptId;

    @Column(name = ApptPaymentConst.COL_APPT_PAYMENT_UID)
    private String apptPaymentUid;

    @Column(name = ApptPaymentConst.COL_STATUS)
    @Convert(converter = ApptPaymentStatusConverter.class)
    private ApptPaymentStatus status;

    @Column(name = ApptPaymentConst.COL_TOTAL_AMOUNT, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal totalAmount;

    @Column(name = ApptPaymentConst.COL_PG_ORDER_ID)
    private String pgOrderId;

    @Column(name = ApptPaymentConst.COL_PG_PAYMENT_ID)
    private String pgPaymentId;

    @Column(name = ApptPaymentConst.COL_PG_FEE, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal pgFee;

    //#region Audit and Versioning Fields
    @Column(name = EntityConst.COL_CREATED_AT, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType createdByUserType;

    @Column(name = EntityConst.COL_UPDATED_AT, nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType updatedByUserType;

    @Version
    @Column(name = EntityConst.COL_VERSION, nullable = false)
    private Long version;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(ApptPaymentEntity oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    @JsonIgnore
    public String getAuditRecordId() {
        return apptPaymentId.toString();
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return ApptPaymentConst.TBL_APPT_PAYMENT;
    }

    @Override
    public ApptPaymentEntity clone() {
        try {
            return (ApptPaymentEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
    //#endregion


}

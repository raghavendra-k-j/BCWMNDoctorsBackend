package sentia.aryamba.clinic_mgmt.modules.password.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.password.constants.EmailOTPConstants;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = EmailOTPConstants.TABLE_NAME)
public class EmailOtp   implements AuditTrackable<EmailOtp>, Cloneable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = EmailOTPConstants.COL_OTP_ID)
    private Long id;

    @Column(name = EmailOTPConstants.COL_EMAIL)
    private String email;

    @Column(name = EmailOTPConstants.COL_OTP)
    private String otp;

    @Column(name = EmailOTPConstants.COL_ATTEMPTS)
    private int attempts;     // for invalid attempts

    @Column(name = EmailOTPConstants.COL_EXPIRES_AT)
    private LocalDateTime expiresAt;

    @Column(name = DBConstants.BasicDateColumns.CREATED_BY, nullable = false, length = 50)
    private Long createdBy;

    @Column(name =DBConstants.BasicDateColumns.CREATED_DATE, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = DBConstants.BasicDateColumns.UPDATED_BY, length = 50)
    private Long updatedBy;

    @Column(name = DBConstants.BasicDateColumns.UPDATED_DATE)
    private LocalDateTime updatedAt;


    @Override
    public List<AuditValue> getAuditData(EmailOtp oldEntity) {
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
        return this.id.toString();
    }

    @Override
    public String getTableName() {
        return EmailOTPConstants.TABLE_NAME;
    }

    @Override
    public EmailOtp clone() {
        try {
            return (EmailOtp) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
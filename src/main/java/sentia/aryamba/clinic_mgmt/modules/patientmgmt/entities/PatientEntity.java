package sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.apache.commons.lang3.StringUtils;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.core.utils.AppStrFormatter;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.conveters.MapStringObjectJsonConverter;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.*;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.AbstractNotifiableData;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.PatientConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = PatientConst.TBL_PATIENT)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class PatientEntity extends AbstractNotifiableData implements AuditTrackable<PatientEntity>, Cloneable, UserEntity {

    @Id
    @Column(name = PatientConst.COL_PATIENT_ID)
    private String patientId;

    @Column(name = PatientConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = PatientConst.COL_BRANCH_ID)
    private Long branchId;

    @Column(name = PatientConst.COL_REG_MODE)
    private String regMode;

    @Column(name = PatientConst.COL_SALUTATION)
    private String salutation;

    //#region Basic Info
    @Column(name = PatientConst.COL_HOSPITAL_NO)
    private String hospitalNo;

    @Column(name = PatientConst.COL_NAME)
    private String name;

    @Column(name = PatientConst.COL_DOB)
    private LocalDate dob;

    @Column(name = PatientConst.COL_AGE_YEARS)
    private Integer ageInYears;

    @Column(name = PatientConst.COL_AGE_MONTHS)
    private Integer ageInMonths;

    @Column(name = PatientConst.COL_PHONE)
    private String phone;

    @Column(name = PatientConst.COL_PHONE_SECONDARY)
    private String phoneSecondary;

    @Column(name = PatientConst.COL_WHATSAPP_NO)
    private String whatsappNo;

    @Column(name = PatientConst.COL_EMAIL)
    private String email;

    // Additional Fields
    @Column(name = PatientConst.COL_PROFILE_PICTURE_URL)
    private String profilePictureUrl;

    @Column(name = PatientConst.COL_OCCUPATION)
    private String occupation;

    // Address
    @Column(name = PatientConst.COL_ADDRESS_LINE_1)
    private String addressLine1;

    @Column(name = PatientConst.COL_ADDRESS_LINE_2)
    private String addressLine2;

    @Column(name = PatientConst.COL_CITY)
    private String city;

    @Column(name = PatientConst.COL_STATE)
    private String state;

    @Column(name = PatientConst.COL_COUNTRY)
    private String country;

    @Column(name = PatientConst.COL_PINCODE)
    private String pincode;
    //#endregion

    //#region Husband Info
    @Column(name = PatientConst.COL_HUSBAND_NAME)
    private String husbandName;

    @Column(name = PatientConst.COL_HUSBAND_OCCUPATION)
    private String husbandOccupation;

    @Column(name = PatientConst.COL_HUSBAND_BLOOD_GROUP)
    @Convert(converter = BloodGroupConverter.class)
    private BloodGroup husbandBloodGroup;

    @Column(name = PatientConst.COL_HUSBAND_BLOOD_RH_FACTOR)
    @Convert(converter = RhFactorConverter.class)
    private RhFactor husbandBloodRhFactor;
    //#endregion

    //#region Medical Details
    @Column(name = PatientConst.COL_BLOOD_GROUP)
    @Convert(converter = BloodGroupConverter.class)
    private BloodGroup bloodGroup;

    @Column(name = PatientConst.COL_BLOOD_RH_FACTOR)
    @Convert(converter = RhFactorConverter.class)
    private RhFactor bloodRhFactor;

    @Column(name = PatientConst.COL_MENSTRUAL_CYCLE)
    @Convert(converter = MenstrualCycleConverter.class)
    private MenstrualCycle menstrualCycle;

    @Column(name = PatientConst.COL_MARRIAGE_STATUS)
    private String marriageStatus;

    @Column(name = PatientConst.COL_HAS_RISKS)
    private Boolean hasRisks;

    @Lob
    @Column(name = PatientConst.COL_RISK_FACTORS)
    private String riskFactors;

    @Lob
    @Column(name = PatientConst.COL_PLAN_OF_MANAGEMENT)
    private String planOfManagement;

    @Lob
    @Column(name = PatientConst.COL_BASIC_COMMENTS)
    private String basicComments;

    @Column(name = PatientConst.COL_PREGNANCY_STATUS)
    @Convert(converter = PregnancyStatusConverter.class)
    private PregnancyStatus pregnancyStatus;

    @Column(name = PatientConst.COL_CONSULTANT_INCHARGE)
    private String consultantIncharge;
    //#endregion

    //#region Emergency Contact
    @Column(name = PatientConst.COL_EMERGENCY_CONTACT_NAME)
    private String emergencyContactName;

    @Column(name = PatientConst.COL_EMERGENCY_CONTACT_RELATIONSHIP)
    private String emergencyContactRelationship;

    @Column(name = PatientConst.COL_EMERGENCY_CONTACT_PHONE)
    private String emergencyContactPhone;
    //#endregion

    //#region Password
    @JsonIgnore
    @Column(name = PatientConst.COL_PASSWORD_HASH)
    private String passwordHash;

    @Column(name = PatientConst.COL_INIT_PASSWORD_CHANGED)
    private Boolean initPasswordChanged;
    //#endregion

    //#region Email and Phone Verification
    @Column(name = PatientConst.COL_PHONE_VERIFIED)
    private Boolean isPhoneVerified;

    @Column(name = PatientConst.COL_PHONE_VERIFIED_AT)
    private LocalDateTime phoneVerifiedAt;

    @Column(name = PatientConst.COL_PHONE_VERIFICATION_SKIPPED_AT)
    private LocalDateTime phoneVerificationSkippedAt;


    @Column(name = PatientConst.COL_EMAIL_VERIFIED)
    private Boolean isEmailVerified;

    @Column(name = PatientConst.COL_EMAIL_VERIFIED_AT)
    private LocalDateTime emailVerifiedAt;

    @Column(name = PatientConst.COL_EMAIL_VERIFICATION_SKIPPED_AT)
    private LocalDateTime emailVerificationSkippedAt;
    //#endregion

    //#region Consent
    @Column(name = EntityConst.COL_CONSENT_ACCEPTED)
    private Boolean consentAccepted;

    @Column(name = EntityConst.COL_CONSENT_ACCEPTED_VERSION)
    private Integer consentAcceptedVersion;

    @Column(name = EntityConst.COL_CONSENT_ACCEPTED_AT)
    private LocalDateTime consentAcceptedAt;

    @Lob
    @Convert(converter = MapStringObjectJsonConverter.class)
    @Column(name = EntityConst.COL_CONSENT_ACCEPTED_META_DATA)
    private Map<String, Object> consentAcceptedMetaData;
    //#endregion

    //#region Computed Account Setup and Onboarding
    @Column(name = PatientConst.COL_ACCOUNT_SETUP_COMPLETED)
    private Boolean accountSetupCompleted;

    @Column(name = PatientConst.COL_ONBOARDING_COMPLETED)
    private Boolean onboardingCompleted;

    @Column(name = PatientConst.COL_AUTHORIZE)
    private Boolean authorize;

    @Column(name = PatientConst.COL_AGREE)
    private Boolean agree;

    @Column(name = PatientConst.COL_ACCOUNT_CREATED_BY)
    private String accountCreatedBy;

    @Column(name = PatientConst.COL_REGDATE)
    private LocalDate regDate;

    @Column(name = PatientConst.COL_REGTIME)
    private LocalTime regTime;
    //#endregion

    //#region Status and Audit Fields
    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON)
    private String inactivatedReason;

    @Column(name = EntityConst.COL_CREATED_BY)
    private String createdBy;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private String updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;
    //#endregion

    //#region Audit and Defaults
    @PrePersist
    protected void onCreate() {
        if (initPasswordChanged == null) initPasswordChanged = Boolean.FALSE;
        if (accountSetupCompleted == null) accountSetupCompleted = Boolean.FALSE;
        if (onboardingCompleted == null) onboardingCompleted = Boolean.FALSE;
        if (isActive == null) isActive = Boolean.TRUE;
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        if (isActive == null) isActive = Boolean.TRUE;
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(PatientEntity oldEntity) {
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
        return patientId.toString();
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return PatientConst.TBL_PATIENT;
    }

    @Override
    public PatientEntity clone() {
        try {
            return (PatientEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
    //#endregion

    public String getResolvedWhatsappNo() {
        if (!StringUtils.isBlank(this.whatsappNo)) {
            return this.whatsappNo;
        } else {
            return this.phone;
        }
    }


    @Override
    public UserType getUserType() {
        return UserType.PATIENT;
    }

    public String getFullName() {
        return AppStrFormatter.fullName(this.name, null, this.salutation);
    }

    @Override
    public String getUserId() {
        return this.patientId;
    }
}

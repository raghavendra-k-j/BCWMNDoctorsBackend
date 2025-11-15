package sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.BloodGroup;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.BloodGroupConverter;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.RhFactor;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.RhFactorConverter;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.PatientConst;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = PatientConst.TBL_PATIENT)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class PatientEntity implements AuditTrackable<PatientEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = PatientConst.COL_PATIENT_ID, nullable = false)
    private Long patientId;

    @Column(name = PatientConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    @Column(name = PatientConst.COL_BRANCH_ID, nullable = false)
    private Long branchId;

    @Column(name = PatientConst.COL_HOSPITAL_NO, length = PatientConst.HOSPITAL_NO_MAX_LEN)
    private String hospitalNo;

    @Column(name = PatientConst.COL_NAME, nullable = false, length = EntityConst.PERSON_FULL_NAME_MAX_LEN)
    private String name;

    @Column(name = PatientConst.COL_DOB)
    private LocalDate dob;

    @Column(name = PatientConst.COL_AGE)
    private Integer age;

    @Column(name = PatientConst.COL_PROFILE_PICTURE_URL, length = EntityConst.FILE_URL_MAX_LEN)
    private String profilePictureUrl;

    @Column(name = PatientConst.COL_OCCUPATION, length = PatientConst.OCCUPATION_MAX_LEN)
    private String occupation;

    @Column(name = PatientConst.COL_PHONE, length = EntityConst.PHONE_MAX_LEN)
    private String phone;

    @Column(name = PatientConst.COL_PHONE_SECONDARY, length = EntityConst.PHONE_MAX_LEN)
    private String phoneSecondary;

    @Column(name = PatientConst.COL_WHATSAPP_NUMBER, length = EntityConst.PHONE_MAX_LEN)
    private String whatsappNumber;

    @Column(name = PatientConst.COL_EMAIL, length = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @Column(name = PatientConst.COL_ADDRESS_LINE_1, length = EntityConst.ADDRESS_LINE_MAX_LEN)
    private String addressLine1;

    @Column(name = PatientConst.COL_ADDRESS_LINE_2, length = EntityConst.ADDRESS_LINE_MAX_LEN)
    private String addressLine2;

    @Column(name = PatientConst.COL_CITY, length = EntityConst.CITY_NAME_MAX_LEN)
    private String city;

    @Column(name = PatientConst.COL_STATE, length = EntityConst.STATE_NAME_MAX_LEN)
    private String state;

    @Column(name = PatientConst.COL_COUNTRY, length = EntityConst.COUNTRY_NAME_MAX_LEN)
    private String country;

    @Column(name = PatientConst.COL_PINCODE, length = EntityConst.PINCODE_LEN)
    private String pincode;

    @Convert(converter = BloodGroupConverter.class)
    @Column(name = PatientConst.COL_BLOOD_GROUP, length = 3)
    private BloodGroup bloodGroup;

    @Convert(converter = RhFactorConverter.class)
    @Column(name = PatientConst.COL_BLOOD_RH_FACTOR, length = 8)
    private RhFactor bloodRhFactor;

    @Column(name = PatientConst.COL_HEIGHT)
    private Double height;

    @Column(name = PatientConst.COL_WEIGHT)
    private Double weight;

    @Column(name = PatientConst.COL_HUSBAND_NAME, length = EntityConst.PERSON_FULL_NAME_MAX_LEN)
    private String husbandName;

    @Column(name = PatientConst.COL_HUSBAND_OCCUPATION, length = PatientConst.OCCUPATION_MAX_LEN)
    private String husbandOccupation;

    @Convert(converter = BloodGroupConverter.class)
    @Column(name = PatientConst.COL_HUSBAND_BLOOD_GROUP, length = 3)
    private BloodGroup husbandBloodGroup;

    @Convert(converter = RhFactorConverter.class)
    @Column(name = PatientConst.COL_HUSBAND_BLOOD_RH_FACTOR, length = 8)
    private RhFactor husbandBloodRhFactor;

    @Column(name = PatientConst.COL_EMERGENCY_CONTACT_NAME, length = EntityConst.PERSON_FULL_NAME_MAX_LEN)
    private String emergencyContactName;

    @Column(name = PatientConst.COL_EMERGENCY_CONTACT_RELATIONSHIP, length = 50)
    private String emergencyContactRelationship;

    @Column(name = PatientConst.COL_EMERGENCY_CONTACT_PHONE, length = EntityConst.PHONE_MAX_LEN)
    private String emergencyContactPhone;

    @Lob
    @Column(name = PatientConst.COL_ALLERGIES)
    private String allergies;

    @Lob
    @Column(name = PatientConst.COL_RISK_FACTORS)
    private String riskFactors;

    @Lob
    @Column(name = PatientConst.COL_PLAN_OF_MANAGEMENT)
    private String planOfManagement;

    @Column(name = PatientConst.COL_PREGNANCY_STATUS)
    private Integer pregnancyStatus;

    @Column(name = PatientConst.COL_MENSTURAL_CYCLE)
    private String mensturalCycle;

    @Column(name = PatientConst.COL_CONSULTANT_INCHARGE)
    private String consultantIncharge;

    @Lob
    @Column(name = PatientConst.COL_COMMENTS)
    private String comments;

    @JsonIgnore
    @Column(name = PatientConst.COL_PASSWORD_HASH, nullable = false, length = EntityConst.PASSWORD_HASH_MAX_LEN)
    private String passwordHash;

    @Column(name = PatientConst.COL_IS_INIT_PASSWORD_CHANGED)
    private Boolean isInitPasswordChanged;

    @Column(name = EntityConst.COL_TAC_ACCEPTED)
    private Boolean tacAccepted;

    @Column(name = EntityConst.COL_TAC_ACCEPTED_AT)
    private LocalDateTime tacAcceptedAt;

    @Column(name = EntityConst.COL_IS_ACTIVE, nullable = false)
    private Boolean isActive;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON, length = EntityConst.INACTIVE_REASON_MAX_LEN)
    private String inactivatedReason;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (isActive == null) isActive = Boolean.TRUE;
        if (isInitPasswordChanged == null) isInitPasswordChanged = Boolean.FALSE;
        if (tacAccepted == null) tacAccepted = Boolean.FALSE;
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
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
}

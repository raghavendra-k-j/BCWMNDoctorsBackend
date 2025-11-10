package sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableActivatableEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.PatientConst;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(
        name = PatientConst.TBL_PATIENT,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = PatientConst.UK_PATIENT_EMAIL,
                        columnNames = PatientConst.COL_EMAIL
                )
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class PatientEntity extends AuditableActivatableEntity implements AuditTrackable<PatientEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = PatientConst.COL_ID, nullable = false)
    private Long id;

    @Column(name = PatientConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    @Column(name = PatientConst.COL_BRANCH_ID, nullable = false)
    private Long branchId;

    @Column(name = PatientConst.COL_NAME, nullable = false, length = EntityConst.PERSON_NAME_PART_MAX_LEN)
    private String name;

    @Column(name = PatientConst.COL_PHOTO_URL, length = EntityConst.FILE_URL_MAX_LEN)
    private String photoUrl;

    @Column(name = PatientConst.COL_HOSPITAL_NO, length = PatientConst.HOSPITAL_NO_MAX_LEN)
    private String hospitalNo;

    @Column(name = PatientConst.COL_DOB)
    private LocalDate dob;

    @Column(name = PatientConst.COL_AGE)
    private Integer age;

    @Column(name = PatientConst.COL_OCCUPATION, length = PatientConst.OCCUPATION_MAX_LEN)
    private String occupation;

    @Column(name = PatientConst.COL_ADDRESS_LINE1, length = EntityConst.ADDRESS_LINE_MAX_LEN)
    private String addressLine1;

    @Column(name = PatientConst.COL_ADDRESS_LINE2, length = EntityConst.ADDRESS_LINE_MAX_LEN)
    private String addressLine2;

    @Column(name = PatientConst.COL_PINCODE, length = EntityConst.PINCODE_LEN)
    private String pincode;

    @Column(name = PatientConst.COL_CITY, length = EntityConst.CITY_NAME_MAX_LEN)
    private String city;

    @Column(name = PatientConst.COL_STATE, length = EntityConst.STATE_NAME_MAX_LEN)
    private String state;

    @Column(name = PatientConst.COL_COUNTRY, length = EntityConst.COUNTRY_NAME_MAX_LEN)
    private String country;

    @Column(name = PatientConst.COL_PHONE_PRIMARY, length = EntityConst.PHONE_MAX_LEN)
    private String phonePrimary;

    @Column(name = PatientConst.COL_PHONE_SECONDARY, length = EntityConst.PHONE_MAX_LEN)
    private String phoneSecondary;

    @Column(name = PatientConst.COL_WHATSAPP_NO, length = EntityConst.PHONE_MAX_LEN)
    private String whatsappNo;

    @Column(name = PatientConst.COL_EMAIL, nullable = false, length = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @Column(name = PatientConst.COL_PASSWORD, length = EntityConst.PASSWORD_HASH_MAX_LEN)
    private String password;

    @Column(name = PatientConst.COL_TAC_ACCEPT)
    private Boolean tacAccept;

    @Column(name = PatientConst.COL_TAC_ACCEPTED_AT)
    private LocalDateTime tacAcceptedAt;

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
        return this.id.toString();
    }

    @Override
    public String getTableName() {
        return PatientConst.TBL_PATIENT;
    }

    @Override
    public PatientEntity clone() {
        try {
            return (PatientEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}

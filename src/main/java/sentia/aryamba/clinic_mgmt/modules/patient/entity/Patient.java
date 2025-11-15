package sentia.aryamba.clinic_mgmt.modules.patient.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.encryption.EncryptionConverter;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = DBConstants.WomanReg.TABLE_NAME)
@Setter
@Getter
public class Patient   implements AuditTrackable<Patient>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.WomanReg.Columns.AUTO_ID)
    private Long Id;
    @Column(name = DBConstants.WomanReg.Columns.WOMAN_ID)
    private String womanId;
    @Column(name = DBConstants.WomanReg.Columns.FACILITY_ID)
    private int facilityId;
    @Column(name = DBConstants.WomanReg.Columns.BRANCH_ID)
    private int branchId;
    @Column(name = DBConstants.WomanReg.Columns.USER_ID)
    private String userId;
    @Column(name = DBConstants.WomanReg.Columns.WOMAN_NAME)
    private String womanName;
    @Column(name = DBConstants.WomanReg.Columns.PHOTO_URL)
    private String photoUrl;
    @Column(name = DBConstants.WomanReg.Columns.HOSPITAL_NO)
    private String hospitalNo;
    @Column(name = DBConstants.WomanReg.Columns.DOB)
    private LocalDate dob;
    @Column(name = DBConstants.WomanReg.Columns.AGE)
    private Integer age;
    @Column(name = DBConstants.WomanReg.Columns.OCCUPATION)
    private String occupation;
    @Column(name = DBConstants.WomanReg.Columns.ADDRESS_LINE1)
    private String addressLine1;
    @Column(name = DBConstants.WomanReg.Columns.ADDRESS_LINE2)
    private String addressLine2;
    @Column(name = DBConstants.WomanReg.Columns.PINCODE)
    private Integer pincode;
    @Column(name = DBConstants.WomanReg.Columns.CITY)
    private String city;
    @Column(name = DBConstants.WomanReg.Columns.STATE)
    private String state;
    @Column(name = DBConstants.WomanReg.Columns.COUNTRY)
    private String country;
//    @Convert(converter = EncryptionConverter.class)
    @Column(name = DBConstants.WomanReg.Columns.PHONE_PRIMARY)
    private String phonePrimary;
    @Column(name = DBConstants.WomanReg.Columns.PHONE_SECONDARY)
    private String phoneSecondary;
    @Column(name = DBConstants.WomanReg.Columns.WHATSAPP_NO)
    private String whatsappNo;
    @Column(name = DBConstants.WomanReg.Columns.EMAIL)
    private String email;
    @Column(name = DBConstants.WomanReg.Columns.BLOOD_GROUP)
    private Integer bloodGroup;
    @Column(name = DBConstants.WomanReg.Columns.BLOOD_RH_FACTOR)
    private Integer bloodRhFactor;
    @Column(name = DBConstants.WomanReg.Columns.HUSBAND_NAME)
    private String husbandName;
    @Column(name = DBConstants.WomanReg.Columns.HUSBAND_OCCUPATION)
    private String husbandOccupation;
    @Column(name = DBConstants.WomanReg.Columns.HUSBAND_BLOOD_GROUP)
    private Integer husbandBloodGroup;
    @Column(name = DBConstants.WomanReg.Columns.EMERGENCY_CONTACT_NAME)
    private String emergencyContactName;
    @Column(name = DBConstants.WomanReg.Columns.EMERGENCY_CONTACT_NO)
    private String emergencyContactNo;
    @Column(name = DBConstants.WomanReg.Columns.EMERGENCY_RELATIONSHIP)
    private String emergencyRelationship;
    @Column(name = DBConstants.WomanReg.Columns.ALLERGIES)
    private String allergies;
//    @Convert(converter = EncryptionConverter.class)
    @Column(name = DBConstants.WomanReg.Columns.REG_RISK_FACTORS)
    private String regRiskFactors;
    @Column(name = DBConstants.WomanReg.Columns.WOMAN_ALLRISKS)
    private String womanAllrisks;
    @Column(name = DBConstants.WomanReg.Columns.PLAN_OF_MANAGEMENT)
    private String planOfManagement;
    @Column(name = DBConstants.WomanReg.Columns.PREGNANCY_STATUS)
    private Integer pregnancyStatus;
    @Column(name = DBConstants.WomanReg.Columns.MENSTURAL_CYCLE)
    private String mensturalCycle;
    @Column(name = DBConstants.WomanReg.Columns.HEIGHT)
    private String height;
    @Column(name = DBConstants.WomanReg.Columns.WEIGHT)
    private String weight;
    @Column(name = DBConstants.WomanReg.Columns.BASIC_COMMENTS)
    private String basicComments;
    @Column(name = DBConstants.WomanReg.Columns.CONSULTANT_INCHARGE)
    private String consultantIncharge;
    @Column(name = DBConstants.WomanReg.Columns.WOMAN_TAC_ACCEPT)
    private Integer womanTACAccept;
    @Column(name = DBConstants.WomanReg.Columns.TAC_ACCEPTEDAT)
    private LocalDateTime TACAcceptedat;
    @Column(name = DBConstants.WomanReg.Columns.WOMAN_ISACTIVE)
    private Integer womanIsactive;
    @Column(name = DBConstants.WomanReg.Columns.INACTIVATED_AT)
    private LocalDateTime inactivatedAt;
    @Column(name = DBConstants.WomanReg.Columns.INACTIVATED_REASON)
    private String inactivatedReason;
    @Column(name = DBConstants.WomanReg.Columns.CREATED_BY)
    private Long createdBy;
    @Column(name = DBConstants.WomanReg.Columns.CREATED_AT)
    private LocalDateTime createdAt;
    @Column(name = DBConstants.WomanReg.Columns.UPDATED_BY)
    private Long updatedBy;
    @Column(name = DBConstants.WomanReg.Columns.UPDATED_AT)
    private LocalDateTime updatedAt;



    @Override
    public Patient clone() {
        try {
            return (Patient) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }



    @Override
    public List<AuditValue> getAuditData(Patient oldEntity) {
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
        return this.Id.toString();
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return DBConstants.WomanReg.TABLE_NAME;
    }

}

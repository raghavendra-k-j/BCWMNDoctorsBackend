package sentia.aryamba.clinic_mgmt.modules.facility.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.core.TableObj;

import java.time.LocalDateTime;

@Setter
@Getter
@Entity
@Table(name = DBConstants.TblFacility.TABLE_NAME)
public class Facility  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.TblFacility.Columns.FACILITY_ID, length = 50)
    private Integer facilityId;

    @Column(name = DBConstants.TblFacility.Columns.FACILITY_NAME, nullable = false, length = 100)
    private String facilityName;

    @Column(name = DBConstants.TblFacility.Columns.FACILITY_TYPE, length = 50)
    private String facilityType;

    @Column(name = DBConstants.TblFacility.Columns.FACILITY_LOGO, length = 255)
    private String facilityLogo;

    @Column(name = DBConstants.TblFacility.Columns.ADDRESS_LINE1, length = 255)
    private String addressLine1;

    @Column(name = DBConstants.TblFacility.Columns.ADDRESS_LANDMARK, length = 255)
    private String addressLandmark;

    @Column(name = DBConstants.TblFacility.Columns.CITY, length = 50)
    private String city;

    @Column(name = DBConstants.TblFacility.Columns.STATE, length = 50)
    private String state;

    @Column(name = DBConstants.TblFacility.Columns.PINCODE, length = 10)
    private String pincode;

    @Column(name = DBConstants.TblFacility.Columns.COUNTRY, length = 50)
    private String country;

    @Column(name = DBConstants.TblFacility.Columns.CONTACT_NUMBER, length = 20)
    private String contactNumber;

    @Column(name = DBConstants.TblFacility.Columns.WEBSITE, length = 100)
    private String website;

    @Column(name = DBConstants.TblFacility.Columns.EMAIL, length = 100)
    private String email;

    @Column(name = DBConstants.TblFacility.Columns.IS_ACTIVE)
    private Boolean isActive;

    @Column(name = DBConstants.TblFacility.Columns.ACTIVATED_AT)
    private LocalDateTime activatedAt;

    @Column(name = DBConstants.TblFacility.Columns.INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = DBConstants.TblFacility.Columns.INACTIVE_REASON, length = 255)
    private String inactiveReason;

    @Column(name = DBConstants.TblFacility.Columns.CREATED_BY, length = 50)
    private String createdBy;

    @Column(name = DBConstants.TblFacility.Columns.CREATED_DATE)
    private LocalDateTime createdDate;

    @Column(name = DBConstants.TblFacility.Columns.UPDATED_BY, length = 50)
    private String updatedBy;

    @Column(name = DBConstants.TblFacility.Columns.UPDATED_DATE)
    private LocalDateTime updatedDate;


}


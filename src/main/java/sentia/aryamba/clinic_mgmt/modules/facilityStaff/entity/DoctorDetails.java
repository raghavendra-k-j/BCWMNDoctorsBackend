package sentia.aryamba.clinic_mgmt.modules.facilityStaff.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.core.TableObj;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;

@Entity
@Getter
@Setter
@Table(name = DBConstants.DoctorDetailsTable.TABLE_NAME)
public class DoctorDetails extends TableObj {
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = DBConstants.DoctorDetailsTable.Columns.FACILITY_ID,
      nullable = false,
      referencedColumnName = DBConstants.TblFacility.Columns.FACILITY_ID)
  private Facility facilityId;

  @OneToOne(fetch = FetchType.LAZY)
  @MapsId
  @JoinColumn(
      name = DBConstants.DoctorDetailsTable.Columns.DOCTOR_ID,
      referencedColumnName = DBConstants.CommonColumns.USER_ID)
  private FacilityStaff facilityStaff;

  @Column(name = DBConstants.DoctorDetailsTable.Columns.BRANCH_ID)
  private int branchId;

  @Id
  @Column(name = DBConstants.DoctorDetailsTable.Columns.DOCTOR_ID)
  private String doctorId;

  @Column(name = DBConstants.DoctorDetailsTable.Columns.SPECIALITY)
  private String doctorSpeciality;

  @Column(name = DBConstants.DoctorDetailsTable.Columns.QUALIFICATION)
  private String doctorQualification;

  @Column(name = DBConstants.DoctorDetailsTable.Columns.REGISTRATION_NO)
  private String doctorRegistrationNo;

  @Column(name = DBConstants.DoctorDetailsTable.Columns.MEDICAL_CERTIFICATE)
  private String doctorMedicalCertificate;

  @Column(name = DBConstants.DoctorDetailsTable.Columns.CAREER_START_DATE)
  private LocalDate careerStartedDate;

  @Column(name = DBConstants.DoctorDetailsTable.Columns.FACILITY_JOINED_DATE)
  private LocalDate facilityJoinedDate;

  @Column(name = DBConstants.DoctorDetailsTable.Columns.YEAR_OF_EXP)
  private Integer yearOfExp;

  @Column(name = DBConstants.DoctorDetailsTable.Columns.DIGITAL_SIGNATURE)
  private String digitalSignature;

}

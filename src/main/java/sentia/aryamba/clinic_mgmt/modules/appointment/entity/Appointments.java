package sentia.aryamba.clinic_mgmt.modules.appointment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = DBConstants.Appointments.TABLE_NAME)
public class Appointments {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.Appointments.Columns.APPOINTMENT_ID)
    private Integer Id;
    
    @Column(name = DBConstants.Appointments.Columns.FACILITY_ID)
    private Integer facilityId;
    
    @Column(name = DBConstants.Appointments.Columns.BRANCH_ID)
    private Integer branchId;

    @Column(name = DBConstants.Appointments.Columns.APPOINTMENT_CODE)
    private String appointmentCode;

    @Column(name = DBConstants.Appointments.Columns.PATIENT_ID)
    private String patientId;
    @Column(name = DBConstants.Appointments.Columns.DOCTOR_ID)
    private String doctorId;
    @Column(name = DBConstants.Appointments.Columns.SLOT_ID)
    private Integer slotId;

    @Column(name = DBConstants.Appointments.Columns.APPOINTMENT_DATE)
    private String appointmentDate;

    @Column(name = DBConstants.Appointments.Columns.APPOINTMENT_START)
    private String appointmentStart;

    @Column(name = DBConstants.Appointments.Columns.APPOINTMENT_END)
    private String appointmentEnd;

    @Column(name = DBConstants.Appointments.Columns.CONSULTATION_TYPE)
    private String consultationType;

    @Column(name = DBConstants.Appointments.Columns.APPOINTMENT_STATUS)
    private String appointmentStatus;

    @Column(name = DBConstants.Appointments.Columns.REASON_FOR_VISIT)
    private String reasonForVisit;

    @Column(name = DBConstants.Appointments.Columns.FEE_COLLECTED)
    private String feeCollected;

    @Column(name = DBConstants.Appointments.Columns.DISCOUNT)
    private String discount;

    @Column(name = DBConstants.Appointments.Columns.PAYMENT_STATUS)
    private String paymentStatus;

    @Column(name = DBConstants.Appointments.Columns.PAYMENT_REFERENCE)
    private String paymentReference;

    @Column(name = DBConstants.Appointments.Columns.MEETING_LINK)
    private String meetingLink;

    @Column(name = DBConstants.Appointments.Columns.MEETING_ID)
    private String meetingId;

    @Column(name = DBConstants.Appointments.Columns.ACCESS_TOKEN)
    private String accessToken;

    @Column(name = DBConstants.Appointments.Columns.MEETING_EXPIRY)
    private String meetingExpiry;

    @Column(name = DBConstants.Appointments.Columns.NOTES)
    private String notes;

    @Column(name = DBConstants.Appointments.Columns.IS_ACTIVE)
    private Integer isActive;

    @Column(name = DBConstants.BasicDateColumns.CREATED_BY, length = 50)
    private String createdBy;

    @Column(name = DBConstants.Appointments.Columns.CREATED_DATE)
    private LocalDateTime createdDate;

    @Column(name = DBConstants.BasicDateColumns.UPDATED_BY, length = 50)
    private String updatedBy;

    @Column(name = DBConstants.Appointments.Columns.UPDATED_DATE)
    private LocalDateTime updatedDate;


}

package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MedicalRecordsStatus;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptDetails {

    private Long apptId;
    private ApptStatus status;
    private ApptDerivedStatus derivedStatus;
    private ApptDerivedPaymentStatus derivedPaymentStatus;
    private Boolean isExpired;
    private LocalDateTime expiredAt;

    private ApptPatientInfo patientInfo;
    private ApptDoctorInfo doctorInfo;
    private ApptSlotInfo slotInfo;

    private ConsultationMode consultationMode;
    private Boolean isFreeAppointment;

    private ApptPaymentInfo paymentInfo;
    private ApptBranchInfo branchInfo;
    private ApptMeetingDetails meetingDetails;

    private LastRescheduleInfo lastRescheduleInfo;
    private ApptCancellationInfo cancellationInfo;

    private ApptVisitInfo visitInfo;

    private ClinicalCategory clinicalCategory;
    private ApptType apptType;
    private String reason;
    private String symptoms;

    private MedicalRecordsStatus medicalRecordsStatus;
    private LocalDateTime createdAt;
}

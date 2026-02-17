package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

@Service
@RequiredArgsConstructor
public class ApptMessageDataMapper {

    private final DateTimeUtils dateTimeUtils;
    private final AppLinkService appLinkService;
    private final MeetingParticipantRepo participantRepo;


    private String getPatientMeetingLink(ApptEntity appointment) {
        if (appointment.getMeetingId() != null) {
            var participants = participantRepo.findAllByApptMeetingId(appointment.getMeetingId());
            var patientParticipantOpt = participants.stream().filter(p -> p.getUserType() != null && p.getUserType().isPatient()).findFirst();
            if (patientParticipantOpt.isPresent()) {
                var patientParticipant = patientParticipantOpt.get();
                return appLinkService.getAppointmentMeetingUrl(patientParticipant.getApptMeetingId(), patientParticipant.getMeetingParticipantId(), patientParticipant.getPassword());
            }
        }
        return null;
    }

    public ApptMessageData bookingConfirmation(ApptEntity appointment, PatientEntity patient, StaffEntity doctor) {
        ApptMessageData apptMessageData = commonData(patient, doctor, appointment);
        String meetingLink = getPatientMeetingLink(appointment);
        apptMessageData.setMeetingLink(meetingLink);
        return apptMessageData;
    }

    public ApptMessageData paymentConfirmation(ApptEntity appointment, PatientEntity patient, StaffEntity doctor, ApptPaymentEntity payment) throws Exception {
        if (payment == null) {
            throw new Exception();
        }
        ApptMessageData apptMessageData = commonData(patient, doctor, appointment);
        apptMessageData.setPaymentAmount(payment.getTotalAmount());
        apptMessageData.setPaymentUrl(appLinkService.getAppointmentPaymentUrl(appointment.getFacilityId(), String.valueOf(appointment.getApptId()))); // todo recheck which url
        String meetingLink = getPatientMeetingLink(appointment);
        apptMessageData.setMeetingLink(meetingLink);
        return apptMessageData;
    }

    public ApptMessageData reScheduleAppointment(ApptEntity appointment, PatientEntity patient, StaffEntity oldStaff, StaffEntity newStaff, DoctorSlotEntity oldslot, DoctorSlotEntity newslot) {
        ApptMessageData apptMessageData = commonData(patient, oldStaff, appointment);
        apptMessageData.setOldApptDateTime(dateTimeUtils.formatDateTime_ddMMMYYYY_hhmmAMPM(oldslot.getStartsAt()));
        apptMessageData.setRescheduledDateTime(dateTimeUtils.formatDateTime_ddMMMYYYY_hhmmAMPM(newslot.getStartsAt()));
        if(!oldStaff.getFirstName().equalsIgnoreCase(newStaff.getFirstName())) {
            apptMessageData.setDoctorName(newStaff.getFirstName());
        }
        String meetingLink = getPatientMeetingLink(appointment);
        apptMessageData.setMeetingLink(meetingLink);
        return apptMessageData;
    }

    private ApptMessageData commonData(PatientEntity patient, StaffEntity doctor, ApptEntity appointment) {
        ApptMessageData data = new ApptMessageData();

        // Patient Details
        data.setPatientName(patient.getName());
        data.setPatientPhone(patient.getPhone());
        data.setPatientWhatsappPhoneno(patient.getWhatsappNo());

        // Doctor Details
        data.setDoctorName("Dr. "+doctor.getFirstName());

        // Appointment Details
        data.setApptDate(dateTimeUtils.fmtDate_ddMMMyyyy(appointment.getApptDate()));
        data.setApptTime(dateTimeUtils.fmtTime(appointment.getStartsAt()));
        return data;
    }

    public ApptMessageData cancelAppointment(ApptEntity appointment, PatientEntity patient, StaffEntity doctor) {
        ApptMessageData apptMessageData = commonData(patient, doctor, appointment);
        return apptMessageData;
    }
}


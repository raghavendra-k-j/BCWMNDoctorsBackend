package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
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

    public ApptMessageData bookingConfirmation(ApptEntity appointment, PatientEntity patient, StaffEntity doctor, ApptPaymentEntity payment) {
        ApptMessageData apptMessageData = commonData(patient, doctor, appointment);
        apptMessageData.setMeetingLink(appLinkService.getAppointmentMeetingUrl(appointment.getFacilityId())); // todo recheck meeting url
        return apptMessageData;
    }

    public ApptMessageData paymentConfirmation(ApptEntity appointment, PatientEntity patient, StaffEntity doctor, ApptPaymentEntity payment) throws Exception {
        if (payment == null) {
            throw new Exception();
        }
        ApptMessageData apptMessageData = commonData(patient, doctor, appointment);
        apptMessageData.setPaymentAmount(payment.getTotalAmount());
        apptMessageData.setPaymentUrl(appLinkService.getAppointmentPaymentUrl(appointment.getFacilityId(), String.valueOf(appointment.getApptId()))); // todo recheck which url
        apptMessageData.setMeetingLink(appLinkService.getAppointmentMeetingUrl(appointment.getFacilityId())); // todo recheck meeting url

        return apptMessageData;
    }

    public ApptMessageData reScheduleAppointment(ApptEntity appointment, PatientEntity patient, StaffEntity oldStaff, StaffEntity newStaff, DoctorSlotEntity oldslot, DoctorSlotEntity newslot) {
        ApptMessageData apptMessageData = commonData(patient, oldStaff, appointment);
        apptMessageData.setOldApptDateTime(String.valueOf(oldslot.getStartsAt()));
        apptMessageData.setRescheduledDateTime(String.valueOf(newslot.getStartsAt()));
        if(!oldStaff.getFirstName().equalsIgnoreCase(newStaff.getFirstName()))
            apptMessageData.setDoctorName(newStaff.getFirstName());
        apptMessageData.setMeetingLink(appLinkService.getAppointmentMeetingUrl(appointment.getFacilityId())); // todo recheck meeting url
        return apptMessageData;
    }
    private ApptMessageData commonData(PatientEntity patient, StaffEntity doctor, ApptEntity appointment) {
        ApptMessageData data = new ApptMessageData();

        // Patient Details
        data.setPatientName(patient.getName());
        data.setPatientPhone(patient.getPhone());
        data.setPatientWhatsappPhoneno(patient.getWhatsappNo());

        // Doctor Details
        data.setDoctorName(doctor.getFirstName());

        // Appointment Details
        data.setApptDate(appointment.getApptDate());
        data.setApptTime(dateTimeUtils.fmtTime(appointment.getStartsAt()));
        return data;
    }

    public ApptMessageData cancelAppointment(ApptEntity appointment, PatientEntity patient, StaffEntity doctor) {
        ApptMessageData apptMessageData = commonData(patient, doctor, appointment);
        return apptMessageData;
    }
}


package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConfirmApptService {

    private final ApptMeetingRepo apptMeetingRepo;
    private final MeetingParticipantRepo meetingParticipantRepo;
    private final ApptRepo apptRepo;
    private final ApptHelper apptHelper;
    private final UIDService uidService;
    private final ApptDetailsService apptDetailsService;
    private final EmailSender emailSender;
    private final AppLinkService appLinkConfig;


    @Transactional
    public ApptDetails confirmAppt(CurrentStaff actor, Long apptId) {
        // Fetch the Appointment Entity
        ApptEntity apptEntity = apptHelper.requiredById(apptId);

        // Create ApptMeetingEntity and participants
        ApptMeetingEntity apptMeetingEntity = createApptMeeting(apptEntity);
        var doctorParticipant = createDoctorParticipant(apptMeetingEntity, apptEntity);
        var patientParticipant = createPatientParticipant(apptMeetingEntity, apptEntity);

        // Update apptEntity
        apptEntity.setStatus(ApptStatus.CONFIRMED);
        apptRepo.save(apptEntity);

        // Get appointment details for email
        ApptDetails apptDetails = apptDetailsService.getApptDetailsById(actor, apptId);

        // Send confirmation emails to patient and doctor
        sendConfirmationEmails(apptDetails, apptEntity, doctorParticipant, patientParticipant);

        return apptDetails;
    }


    private ApptMeetingEntity createApptMeeting(ApptEntity apptEntity) {
        var meetingEntity = new ApptMeetingEntity();
        meetingEntity.setMeetingUid(uidService.generateUID());
        meetingEntity.setApptId(apptEntity.getApptId());
        return apptMeetingRepo.save(meetingEntity);
    }

    private MeetingParticipantEntity createDoctorParticipant(ApptMeetingEntity meeting, ApptEntity appt) {
        var participant = MeetingParticipantEntity.builder()
                .meetingParticipantId(uidService.generateUID())
                .meetingId(meeting.getApptMeetingId())
                .staffId(appt.getDoctorId())
                .patientId(null)
                .sessionToken(uidService.generateUID())
                .build();
        return meetingParticipantRepo.save(participant);
    }

    private MeetingParticipantEntity createPatientParticipant(ApptMeetingEntity meeting, ApptEntity appt) {
        var participant = MeetingParticipantEntity.builder()
                .meetingParticipantId(uidService.generateUID())
                .meetingId(meeting.getApptMeetingId())
                .staffId(null)
                .patientId(appt.getPatientId())
                .sessionToken(uidService.generateUID())
                .build();
        return meetingParticipantRepo.save(participant);
    }

    private void sendConfirmationEmails(ApptDetails apptDetails, ApptEntity apptEntity,
                                         MeetingParticipantEntity doctorParticipant,
                                         MeetingParticipantEntity patientParticipant) {
        // Send email to patient
        if (apptDetails.getPatientInfo() != null && apptDetails.getPatientInfo().getEmail() != null) {
            sendPatientEmail(apptDetails, apptEntity, patientParticipant.getSessionToken());
        }

        // Send email to doctor
        if (apptDetails.getDoctorInfo() != null && apptDetails.getDoctorInfo().getEmail() != null) {
            sendDoctorEmail(apptDetails, apptEntity, doctorParticipant.getSessionToken());
        }
    }

    private void sendPatientEmail(ApptDetails apptDetails, ApptEntity apptEntity, String sessionToken) {
        String patientEmail = apptDetails.getPatientInfo().getEmail();
        String patientName = apptDetails.getPatientInfo().getName();
        String doctorName = getDoctorFullName(apptDetails);
        String meetingUrl = buildMeetingUrl(apptEntity, sessionToken);

        String subject = "Appointment Confirmed - Aryamba Clinic";
        String body = buildPatientEmailBody(patientName, doctorName, meetingUrl, apptDetails);

        EmailSenderReq request = new EmailSenderReq();
        request.setTo(patientEmail);
        request.setSubject(subject);
        request.setBody(body);
        request.setType(EmailType.HTML);

        var result = emailSender.sendEmail(request);
        if (result.isSuccess()) {
            log.info("Confirmation email sent to patient: {}", patientEmail);
        } else {
            log.error("Failed to send confirmation email to patient: {} - {}", patientEmail, result.getMessage());
        }
    }

    private void sendDoctorEmail(ApptDetails apptDetails, ApptEntity apptEntity, String sessionToken) {
        String doctorEmail = apptDetails.getDoctorInfo().getEmail();
        String doctorName = getDoctorFullName(apptDetails);
        String patientName = apptDetails.getPatientInfo() != null ? apptDetails.getPatientInfo().getName() : "Patient";
        String meetingUrl = buildMeetingUrl(apptEntity, sessionToken);

        String subject = "New Appointment Confirmed - Aryamba Clinic";
        String body = buildDoctorEmailBody(doctorName, patientName, meetingUrl, apptDetails);

        EmailSenderReq request = new EmailSenderReq();
        request.setTo(doctorEmail);
        request.setSubject(subject);
        request.setBody(body);
        request.setType(EmailType.HTML);

        var result = emailSender.sendEmail(request);
        if (result.isSuccess()) {
            log.info("Confirmation email sent to doctor: {}", doctorEmail);
        } else {
            log.error("Failed to send confirmation email to doctor: {} - {}", doctorEmail, result.getMessage());
        }
    }

    private String buildMeetingUrl(ApptEntity apptEntity, String sessionToken) {
        return appLinkConfig.getAppointmentMeetingUrl(apptEntity.getFacilityId()) + "?token=" + sessionToken;
    }

    private String getDoctorFullName(ApptDetails apptDetails) {
        if (apptDetails.getDoctorInfo() == null) return "Doctor";
        String firstName = apptDetails.getDoctorInfo().getFirstName();
        String lastName = apptDetails.getDoctorInfo().getLastName();
        if (firstName == null && lastName == null) return "Doctor";
        if (firstName == null) return lastName;
        if (lastName == null) return firstName;
        return firstName + " " + lastName;
    }

    private String buildPatientEmailBody(String patientName, String doctorName, String meetingUrl, ApptDetails apptDetails) {
        String slotInfo = "";
        if (apptDetails.getSlotInfo() != null && apptDetails.getSlotInfo().getStartsAt() != null) {
            slotInfo = "<p><strong>Scheduled Time:</strong> " + apptDetails.getSlotInfo().getStartsAt() + "</p>";
        }

        return """
                <html>
                <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                    <h2 style="color: #2c5aa0;">Appointment Confirmed</h2>
                    <p>Dear %s,</p>
                    <p>Your appointment with <strong>Dr. %s</strong> has been confirmed.</p>
                    %s
                    <p>Please use the link below to join your consultation:</p>
                    <p style="margin: 20px 0;">
                        <a href="%s" style="background-color: #2c5aa0; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; display: inline-block;">
                            Join Meeting
                        </a>
                    </p>
                    <p>Or copy this link: <a href="%s">%s</a></p>
                    <br>
                    <p>Best regards,<br>Aryamba Clinic</p>
                </body>
                </html>
                """.formatted(patientName, doctorName, slotInfo, meetingUrl, meetingUrl, meetingUrl);
    }

    private String buildDoctorEmailBody(String doctorName, String patientName, String meetingUrl, ApptDetails apptDetails) {
        String slotInfo = "";
        if (apptDetails.getSlotInfo() != null && apptDetails.getSlotInfo().getStartsAt() != null) {
            slotInfo = "<p><strong>Scheduled Time:</strong> " + apptDetails.getSlotInfo().getStartsAt() + "</p>";
        }

        return """
                <html>
                <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                    <h2 style="color: #2c5aa0;">New Appointment Confirmed</h2>
                    <p>Dear Dr. %s,</p>
                    <p>A new appointment with patient <strong>%s</strong> has been confirmed.</p>
                    %s
                    <p>Please use the link below to join the consultation:</p>
                    <p style="margin: 20px 0;">
                        <a href="%s" style="background-color: #2c5aa0; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; display: inline-block;">
                            Join Meeting
                        </a>
                    </p>
                    <p>Or copy this link: <a href="%s">%s</a></p>
                    <br>
                    <p>Best regards,<br>Aryamba Clinic</p>
                </body>
                </html>
                """.formatted(doctorName, patientName, slotInfo, meetingUrl, meetingUrl, meetingUrl);
    }
}


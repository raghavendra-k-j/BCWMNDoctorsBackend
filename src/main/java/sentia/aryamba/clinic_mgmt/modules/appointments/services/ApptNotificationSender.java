package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.modules.appointments.config.ApptThreadConfig;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCancelledNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCompletedNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptNotificationContext;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptRescheduledNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.UserContactInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppAmtUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.Channel;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateEntity;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateService;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.TemplateFormatUtils;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messagingchannel.senders.EmailChannelSender;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.math.BigDecimal;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ApptNotificationSender {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final FacilityRepo facilityRepo;
    private final BranchRepo branchRepo;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;

    private final ApptConfigHelper apptConfigHelper;
    private final ApptHelper apptHelper;
    private final AppLinkService appLinkService;
    private final AppAmtUtils appAmtUtils;
    private final DateTimeUtils dateTimeUtils;
    private final EmailSender emailSender;
    private final SmsSender smsSender;
    private final WhatsAppSender whatsAppSender;
    private final MessagingTemplateService templateService;
    private final SpringTemplateEngine templateEngine;
    private final TemplateFormatUtils templateFormatUtils;
    private final EmailChannelSender emailChannelSender;
    private final ApptEmailNotificationMapper emailMapper;

    @Async(ApptThreadConfig.APPT_CREATE_NOTIFICATION_EXECUTOR)
    public void sendCreatedNotification(@NotNull Long apptId) {
        try {
            ApptNotificationDto dto = fetchAndBuildDto(apptId);
            if (dto != null) {
                sendCreatedNotificationInternal(dto);
            }
        } catch (Exception e) {
            log.error("Failed to send created notification for apptId: {}", apptId, e);
        }
    }

    @Async(ApptThreadConfig.APPT_CREATE_NOTIFICATION_EXECUTOR)
    public void sendCreatedNotification(@NotNull ApptNotificationDto dto) {
        try {
            sendCreatedNotificationInternal(dto);
        } catch (Exception e) {
            log.error("Failed to send created notification for apptId: {}", dto.apptId(), e);
        }
    }

    private void sendCreatedNotificationInternal(ApptNotificationDto dto) {
        List<Channel> enabledChannels = apptConfigHelper.getCreateNotificationChannels(dto.facilityId());
        UserContactInfo contact = dto.patientContactInfo();
        ApptNotificationContext ctx = buildContextFromDto(dto);

        // Send to Patient via SMS/WhatsApp (legacy)
        if (enabledChannels.contains(Channel.SMS) && contact.phone() != null) {
            sendSms(contact.phone(), dto.facilityId(), MessageTemplateKeys.SMS_APPT_CREATED_PATIENT, ctx);
        }

        if (enabledChannels.contains(Channel.WHATSAPP) && contact.whatsAppNo() != null) {
            sendWhatsApp(contact.whatsAppNo(), dto.facilityId(), MessageTemplateKeys.WHATSAPP_APPT_CREATED_PATIENT, ctx);
        }

        // Send Email to Patient and Doctor using new email sender
        sendCreatedEmails(dto, ApptStatus.TENTATIVE);
    }

    /**
     * Sends appointment created emails to both patient and doctor.
     */
    private void sendCreatedEmails(ApptNotificationDto dto, ApptStatus status) {
        // Send to Patient
        if (dto.patientContactInfo() != null && StringUtils.isNotBlank(dto.patientContactInfo().email())) {
            String patientTemplatePath = emailMapper.getPatientTemplatePath(dto, status);
            Context patientContext = emailMapper.buildPatientContext(dto, status);
            boolean sent = emailChannelSender.sendWithThymeleaf(dto.patientContactInfo().email(), patientTemplatePath, patientContext);
            if (sent) {
                log.info("Appointment created email sent to patient: {}", dto.patientContactInfo().email());
            } else {
                log.warn("Failed to send appointment created email to patient: {}", dto.patientContactInfo().email());
            }
        }

        // Send to Doctor
        if (StringUtils.isNotBlank(dto.doctorEmail())) {
            String doctorTemplatePath = emailMapper.getDoctorTemplatePath(dto, status);
            Context doctorContext = emailMapper.buildDoctorContext(dto, status);
            boolean sent = emailChannelSender.sendWithThymeleaf(dto.doctorEmail(), doctorTemplatePath, doctorContext);
            if (sent) {
                log.info("Appointment created email sent to doctor: {}", dto.doctorEmail());
            } else {
                log.warn("Failed to send appointment created email to doctor: {}", dto.doctorEmail());
            }
        }
    }

    @Async(ApptThreadConfig.APPT_CONFIRM_NOTIFICATION_EXECUTOR)
    public void sendConfirmedNotification(@NotNull Long apptId) {
        try {
            ApptNotificationDto dto = fetchAndBuildDto(apptId);
            if (dto != null) {
                sendConfirmedNotificationInternal(dto);
            }
        } catch (Exception e) {
            log.error("Failed to send confirmed notification for apptId: {}", apptId, e);
        }
    }

    @Async(ApptThreadConfig.APPT_CONFIRM_NOTIFICATION_EXECUTOR)
    public void sendConfirmedNotification(@NotNull ApptNotificationDto dto) {
        try {
            sendConfirmedNotificationInternal(dto);
        } catch (Exception e) {
            log.error("Failed to send confirmed notification for apptId: {}", dto.apptId(), e);
        }
    }

    private void sendConfirmedNotificationInternal(ApptNotificationDto dto) {
        List<Channel> enabledChannels = apptConfigHelper.getConfirmNotificationChannels(dto.facilityId());
        UserContactInfo contact = dto.patientContactInfo();
        ApptNotificationContext ctx = buildContextFromDto(dto);
        ctx.setMeetingLink(appLinkService.getAppointmentMeetingUrl(dto.facilityId()) + "/" + dto.apptId());

        // Send to Patient via SMS/WhatsApp (legacy)
        if (enabledChannels.contains(Channel.SMS) && contact.phone() != null) {
            sendSms(contact.phone(), dto.facilityId(), MessageTemplateKeys.SMS_APPT_CONFIRMED_PATIENT, ctx);
        }

        if (enabledChannels.contains(Channel.WHATSAPP) && contact.whatsAppNo() != null) {
            sendWhatsApp(contact.whatsAppNo(), dto.facilityId(), MessageTemplateKeys.WHATSAPP_APPT_CONFIRMED_PATIENT, ctx);
        }

        // Send Email to Patient and Doctor using new email sender
        sendCreatedEmails(dto, ApptStatus.CONFIRMED);
    }

    @Async(ApptThreadConfig.APPT_RESCHEDULE_NOTIFICATION_EXECUTOR)
    public void sendRescheduledNotification(@NotNull Long apptId) {
        // Use this only if you need to fetch from DB; prefer DTO method
        log.warn("sendRescheduledNotification(Long apptId) not fully implemented. Use DTO method instead.");
    }

    @Async(ApptThreadConfig.APPT_RESCHEDULE_NOTIFICATION_EXECUTOR)
    public void sendRescheduledNotification(@NotNull ApptRescheduledNotificationDto dto) {
        try {
            sendRescheduledNotificationInternal(dto);
        } catch (Exception e) {
            log.error("Failed to send rescheduled notification for apptId: {}", dto.apptId(), e);
        }
    }

    private void sendRescheduledNotificationInternal(ApptRescheduledNotificationDto dto) {
        boolean doctorChanged = !dto.doctorName().equals(dto.oldDoctorName());

        // Send to Patient
        if (dto.patientContactInfo() != null && StringUtils.isNotBlank(dto.patientContactInfo().email())) {
            Context patientContext = emailMapper.buildRescheduledPatientContext(dto);
            boolean sent = emailChannelSender.sendWithThymeleaf(
                    dto.patientContactInfo().email(),
                    ApptEmailNotificationMapper.TEMPLATE_APPT_RESCHEDULED_PATIENT,
                    patientContext
            );
            if (sent) {
                log.info("Appointment rescheduled email sent to patient: {}", dto.patientContactInfo().email());
            } else {
                log.warn("Failed to send appointment rescheduled email to patient: {}", dto.patientContactInfo().email());
            }
        }

        // Send to New Doctor
        if (StringUtils.isNotBlank(dto.doctorEmail())) {
            Context newDoctorContext = emailMapper.buildRescheduledNewDoctorContext(dto);
            boolean sent = emailChannelSender.sendWithThymeleaf(
                    dto.doctorEmail(),
                    ApptEmailNotificationMapper.TEMPLATE_APPT_RESCHEDULED_NEW_DOCTOR,
                    newDoctorContext
            );
            if (sent) {
                log.info("Appointment rescheduled email sent to new doctor: {}", dto.doctorEmail());
            } else {
                log.warn("Failed to send appointment rescheduled email to new doctor: {}", dto.doctorEmail());
            }
        }

        // Send to Old Doctor (only if doctor changed and old doctor email exists)
        if (doctorChanged && StringUtils.isNotBlank(dto.oldDoctorEmail())) {
            Context oldDoctorContext = emailMapper.buildRescheduledOldDoctorContext(dto);
            boolean sent = emailChannelSender.sendWithThymeleaf(
                    dto.oldDoctorEmail(),
                    ApptEmailNotificationMapper.TEMPLATE_APPT_RESCHEDULED_OLD_DOCTOR,
                    oldDoctorContext
            );
            if (sent) {
                log.info("Appointment cancelled email sent to old doctor: {}", dto.oldDoctorEmail());
            } else {
                log.warn("Failed to send appointment cancelled email to old doctor: {}", dto.oldDoctorEmail());
            }
        }
    }

    @Async(ApptThreadConfig.APPT_CANCEL_NOTIFICATION_EXECUTOR)
    public void sendCancelledNotification(@NotNull Long apptId) {
        try {
            ApptCancelledNotificationDto dto = fetchAndBuildCancelledDto(apptId);
            if (dto != null) {
                sendCancelledNotificationInternal(dto);
            }
        } catch (Exception e) {
            log.error("Failed to send cancelled notification for apptId: {}", apptId, e);
        }
    }

    @Async(ApptThreadConfig.APPT_CANCEL_NOTIFICATION_EXECUTOR)
    public void sendCancelledNotification(@NotNull ApptCancelledNotificationDto dto) {
        try {
            sendCancelledNotificationInternal(dto);
        } catch (Exception e) {
            log.error("Failed to send cancelled notification for apptId: {}", dto.apptId(), e);
        }
    }

    private void sendCancelledNotificationInternal(ApptCancelledNotificationDto dto) {
        // Send to Patient
        if (dto.patientContactInfo() != null && StringUtils.isNotBlank(dto.patientContactInfo().email())) {
            Context patientContext = emailMapper.buildCancelledPatientContext(dto);
            boolean sent = emailChannelSender.sendWithThymeleaf(
                    dto.patientContactInfo().email(),
                    ApptEmailNotificationMapper.TEMPLATE_APPT_CANCELLED_PATIENT,
                    patientContext
            );
            if (sent) {
                log.info("Appointment cancelled email sent to patient: {}", dto.patientContactInfo().email());
            } else {
                log.warn("Failed to send appointment cancelled email to patient: {}", dto.patientContactInfo().email());
            }
        }

        // Send to Doctor
        if (StringUtils.isNotBlank(dto.doctorEmail())) {
            Context doctorContext = emailMapper.buildCancelledDoctorContext(dto);
            boolean sent = emailChannelSender.sendWithThymeleaf(
                    dto.doctorEmail(),
                    ApptEmailNotificationMapper.TEMPLATE_APPT_CANCELLED_DOCTOR,
                    doctorContext
            );
            if (sent) {
                log.info("Appointment cancelled email sent to doctor: {}", dto.doctorEmail());
            } else {
                log.warn("Failed to send appointment cancelled email to doctor: {}", dto.doctorEmail());
            }
        }
    }

    @Async(ApptThreadConfig.APPT_COMPLETED_NOTIFICATION_EXECUTOR)
    public void sendCompletedNotification(@NotNull Long apptId) {
        try {
            ApptCompletedNotificationDto dto = fetchAndBuildCompletedDto(apptId);
            if (dto != null) {
                sendCompletedNotificationInternal(dto);
            }
        } catch (Exception e) {
            log.error("Failed to send completed notification for apptId: {}", apptId, e);
        }
    }

    @Async(ApptThreadConfig.APPT_COMPLETED_NOTIFICATION_EXECUTOR)
    public void sendCompletedNotification(@NotNull ApptCompletedNotificationDto dto) {
        try {
            sendCompletedNotificationInternal(dto);
        } catch (Exception e) {
            log.error("Failed to send completed notification for apptId: {}", dto.apptId(), e);
        }
    }

    private void sendCompletedNotificationInternal(ApptCompletedNotificationDto dto) {
        // Send to Patient
        if (dto.patientContactInfo() != null && StringUtils.isNotBlank(dto.patientContactInfo().email())) {
            Context patientContext = emailMapper.buildCompletedPatientContext(dto);
            boolean sent = emailChannelSender.sendWithThymeleaf(
                    dto.patientContactInfo().email(),
                    ApptEmailNotificationMapper.TEMPLATE_APPT_COMPLETED_PATIENT,
                    patientContext
            );
            if (sent) {
                log.info("Appointment completed email sent to patient: {}", dto.patientContactInfo().email());
            } else {
                log.warn("Failed to send appointment completed email to patient: {}", dto.patientContactInfo().email());
            }
        }

        // Send to Doctor
        if (StringUtils.isNotBlank(dto.doctorEmail())) {
            Context doctorContext = emailMapper.buildCompletedDoctorContext(dto);
            boolean sent = emailChannelSender.sendWithThymeleaf(
                    dto.doctorEmail(),
                    ApptEmailNotificationMapper.TEMPLATE_APPT_COMPLETED_DOCTOR,
                    doctorContext
            );
            if (sent) {
                log.info("Appointment completed email sent to doctor: {}", dto.doctorEmail());
            } else {
                log.warn("Failed to send appointment completed email to doctor: {}", dto.doctorEmail());
            }
        }
    }

    private ApptNotificationDto fetchAndBuildDto(Long apptId) {
        ApptEntity appt = apptRepo.findById(apptId).orElse(null);
        if (appt == null) {
            log.warn("Cannot build notification DTO: appointment {} not found", apptId);
            return null;
        }

        FacilityEntity facility = facilityRepo.findById(appt.getFacilityId()).orElse(null);
        if (facility == null) {
            log.warn("Cannot build notification DTO: facility {} not found", appt.getFacilityId());
            return null;
        }

        BranchEntity branch = appt.getBranchId() != null ? branchRepo.findById(appt.getBranchId()).orElse(null) : null;

        StaffEntity doctor = staffRepo.findById(appt.getDoctorId()).orElse(null);
        if (doctor == null) {
            log.warn("Cannot build notification DTO: doctor {} not found", appt.getDoctorId());
            return null;
        }

        PatientEntity patient = patientRepo.findById(appt.getPatientId()).orElse(null);
        if (patient == null) {
            log.warn("Cannot build notification DTO: patient {} not found", appt.getPatientId());
            return null;
        }

        ApptPaymentEntity payment = apptPaymentRepo.findByApptId(apptId).orElse(null);

        UserContactInfo patientContact = new UserContactInfo(
            patient.getEmail(),
            patient.getPhone(),
            patient.getResolvedWhatsappNo()
        );

        String branchAddress = null;
        if (branch != null) {
            branchAddress = String.format("%s, %s - %s",
                branch.getAddressLine1(),
                branch.getCity(),
                branch.getPincode());
        }

        return new ApptNotificationDto(
            appt.getApptId(),
            appt.getStartsAt(),
            appt.getEndsAt(),
            appt.getHoldExpiresAt(),
            appt.getIsFreeAppointment(),
            appt.getTotalAmount(),
            appt.getConsultationMode(),
            facility.getFacilityId(),
            facility.getName(),
            facility.getContactNumber(),
            facility.getEmail(),
            branch != null ? branch.getBranchId() : null,
            branch != null ? branch.getName() : null,
            branchAddress,
            branch != null ? branch.getContactNumber() : null,
            doctor.getStaffId(),
            doctor.getFirstName() + " " + doctor.getLastName(),
            doctor.getEmail(),
            patient.getPatientId(),
            patient.getName(),
            patientContact,
            payment != null ? payment.getApptPaymentId() : null
        );
    }

    private ApptCancelledNotificationDto fetchAndBuildCancelledDto(Long apptId) {
        ApptEntity appt = apptRepo.findById(apptId).orElse(null);
        if (appt == null) {
            log.warn("Cannot build cancelled notification DTO: appointment {} not found", apptId);
            return null;
        }

        FacilityEntity facility = facilityRepo.findById(appt.getFacilityId()).orElse(null);
        if (facility == null) {
            log.warn("Cannot build cancelled notification DTO: facility {} not found", appt.getFacilityId());
            return null;
        }

        BranchEntity branch = appt.getBranchId() != null ? branchRepo.findById(appt.getBranchId()).orElse(null) : null;

        StaffEntity doctor = staffRepo.findById(appt.getDoctorId()).orElse(null);
        if (doctor == null) {
            log.warn("Cannot build cancelled notification DTO: doctor {} not found", appt.getDoctorId());
            return null;
        }

        PatientEntity patient = patientRepo.findById(appt.getPatientId()).orElse(null);
        if (patient == null) {
            log.warn("Cannot build cancelled notification DTO: patient {} not found", appt.getPatientId());
            return null;
        }

        ApptPaymentEntity payment = apptPaymentRepo.findByApptId(apptId).orElse(null);

        UserContactInfo patientContact = new UserContactInfo(
            patient.getEmail(),
            patient.getPhone(),
            patient.getResolvedWhatsappNo()
        );

        String branchAddress = null;
        String branchPhone = null;
        if (branch != null) {
            branchAddress = String.format("%s, %s - %s",
                branch.getAddressLine1(),
                branch.getCity(),
                branch.getPincode());
            branchPhone = branch.getContactNumber();
        }

        // Get cancellation reason from ApptCancellationEntity
        String cancellationReason = null;
        // Note: You may need to inject ApptCancellationRepo to fetch the cancellation reason
        // For now, setting it to null, can be enhanced later

        return new ApptCancelledNotificationDto(
            appt.getApptId(),
            appt.getStartsAt(),
            appt.getEndsAt(),
            appt.getHoldExpiresAt(),
            appt.getIsFreeAppointment(),
            appt.getTotalAmount(),
            appt.getConsultationMode(),
            facility.getFacilityId(),
            facility.getName(),
            facility.getContactNumber(),
            facility.getEmail(),
            branch != null ? branch.getBranchId() : null,
            branch != null ? branch.getName() : null,
            branchAddress,
            branchPhone,
            doctor.getStaffId(),
            doctor.getFirstName() + " " + doctor.getLastName(),
            doctor.getEmail(),
            patient.getPatientId(),
            patient.getName(),
            patientContact,
            payment != null ? payment.getApptPaymentId() : null,
            cancellationReason
        );
    }

    private ApptCompletedNotificationDto fetchAndBuildCompletedDto(Long apptId) {
        ApptEntity appt = apptRepo.findById(apptId).orElse(null);
        if (appt == null) {
            log.warn("Cannot build completed notification DTO: appointment {} not found", apptId);
            return null;
        }

        FacilityEntity facility = facilityRepo.findById(appt.getFacilityId()).orElse(null);
        if (facility == null) {
            log.warn("Cannot build completed notification DTO: facility {} not found", appt.getFacilityId());
            return null;
        }

        BranchEntity branch = appt.getBranchId() != null ? branchRepo.findById(appt.getBranchId()).orElse(null) : null;

        StaffEntity doctor = staffRepo.findById(appt.getDoctorId()).orElse(null);
        if (doctor == null) {
            log.warn("Cannot build completed notification DTO: doctor {} not found", appt.getDoctorId());
            return null;
        }

        PatientEntity patient = patientRepo.findById(appt.getPatientId()).orElse(null);
        if (patient == null) {
            log.warn("Cannot build completed notification DTO: patient {} not found", appt.getPatientId());
            return null;
        }

        ApptPaymentEntity payment = apptPaymentRepo.findByApptId(apptId).orElse(null);

        UserContactInfo patientContact = new UserContactInfo(
            patient.getEmail(),
            patient.getPhone(),
            patient.getResolvedWhatsappNo()
        );

        String branchAddress = null;
        String branchPhone = null;
        if (branch != null) {
            branchAddress = String.format("%s, %s - %s",
                branch.getAddressLine1(),
                branch.getCity(),
                branch.getPincode());
            branchPhone = branch.getContactNumber();
        }

        return new ApptCompletedNotificationDto(
            appt.getApptId(),
            appt.getStartsAt(),
            appt.getEndsAt(),
            appt.getCompletedAt(),
            appt.getIsFreeAppointment(),
            appt.getTotalAmount(),
            appt.getConsultationMode(),
            facility.getFacilityId(),
            facility.getName(),
            facility.getContactNumber(),
            facility.getEmail(),
            branch != null ? branch.getBranchId() : null,
            branch != null ? branch.getName() : null,
            branchAddress,
            branchPhone,
            doctor.getStaffId(),
            doctor.getFirstName() + " " + doctor.getLastName(),
            doctor.getEmail(),
            patient.getPatientId(),
            patient.getName(),
            patientContact,
            payment != null ? payment.getApptPaymentId() : null
        );
    }

    private ApptNotificationContext buildContextFromDto(ApptNotificationDto dto) {
        ApptNotificationContext ctx = new ApptNotificationContext();

        ctx.setApptId(dto.apptId());
        ctx.setAppointmentDate(dto.startsAt() != null ? dto.startsAt().toLocalDate() : null);
        ctx.setStartTime(dto.startsAt() != null ? dto.startsAt().toLocalTime() : null);
        ctx.setEndTime(dto.endsAt() != null ? dto.endsAt().toLocalTime() : null);

        ctx.setPatientId(dto.patientId());
        ctx.setPatientName(dto.patientName());
        ctx.setPatientEmail(dto.patientContactInfo().email());

        ctx.setDoctorId(dto.doctorId());
        ctx.setDoctorName(dto.doctorName());
        ctx.setDoctorEmail(dto.doctorEmail());

        ctx.setFacilityId(dto.facilityId());
        ctx.setFacilityName(dto.facilityName());

        ctx.setBranchId(dto.branchId());
        ctx.setBranchName(dto.branchName());
        ctx.setBranchAddress(dto.branchAddress());

        boolean isOnline = ConsultationMode.ONLINE.equals(dto.consultationMode());
        ctx.setOnline(isOnline);
        ctx.setConsultationMode(isOnline ? "Online Consultation" : "In-Person Visit");

        ctx.setAppointmentLink(appLinkService.getPatientApptUrl(dto.facilityId(), String.valueOf(dto.apptId())));

        boolean hasPayment = !Boolean.TRUE.equals(dto.isFreeAppointment()) && dto.totalAmount() != null && dto.totalAmount().compareTo(BigDecimal.ZERO) > 0;
        ctx.setHasPayment(hasPayment);
        if (hasPayment) {
            ctx.setTotalAmount(appAmtUtils.fmtAmountWithSymbol(dto.totalAmount()));
            ctx.setPaymentLink(appLinkService.getApptPaymentUrl(dto.facilityId(), String.valueOf(dto.apptId())));
            if (dto.holdExpiresAt() != null) {
                ctx.setHoldExpiresAtFormatted(dateTimeUtils.fmtTime(dto.holdExpiresAt()));
                ctx.setHoldExpiryNote(apptHelper.formatHoldExpiryNote(dto.holdExpiresAt()));
            }
        }

        return ctx;
    }

    private Context buildThymeleafContext(ApptNotificationContext ctx) {
        Context context = new Context();

        context.setVariable("patientName", safe(ctx.getPatientName()));
        context.setVariable("doctorName", safe(ctx.getDoctorName()));

        context.setVariable("appointmentDate", formatDate(ctx.getAppointmentDate()));
        context.setVariable("startTime", formatTime(ctx.getStartTime()));
        context.setVariable("endTime", formatTime(ctx.getEndTime()));
        context.setVariable("appointmentType", safe(ctx.getAppointmentType()));

        context.setVariable("appointmentLink", safe(ctx.getAppointmentLink()));
        context.setVariable("paymentLink", safe(ctx.getPaymentLink()));
        context.setVariable("meetingLink", safe(ctx.getMeetingLink()));

        context.setVariable("hasPayment", ctx.isHasPayment());
        context.setVariable("totalAmount", safe(ctx.getTotalAmount()));
        context.setVariable("holdExpiresAtFormatted", safe(ctx.getHoldExpiresAtFormatted()));
        context.setVariable("holdExpiryNote", safe(ctx.getHoldExpiryNote()));

        context.setVariable("branchName", safe(ctx.getBranchName()));
        context.setVariable("branchAddress", safe(ctx.getBranchAddress()));

        context.setVariable("consultationMode", safe(ctx.getConsultationMode()));
        context.setVariable("isOnline", ctx.isOnline());

        context.setVariable("facilityName", safe(ctx.getFacilityName()));

        return context;
    }

    private void sendEmail(String to, Long facilityId, String templateKey, ApptNotificationContext ctx) {
        try {
            MessagingTemplateEntity template = templateService.templateByKey(facilityId, templateKey);
            if (template == null) {
                log.error("Email template not found: {} for facility {}", templateKey, facilityId);
                return;
            }

            Context thymeleafContext = buildThymeleafContext(ctx);
            String subject = templateEngine.process(template.getSubject(), thymeleafContext);
            String content = templateEngine.process(template.getContent(), thymeleafContext);

            EmailSenderReq req = new EmailSenderReq();
            req.setTo(to);
            req.setSubject(subject);
            req.setBody(content);
            req.setType(EmailType.HTML);

            var result = emailSender.sendEmail(facilityId, req);
            if (!result.isSuccess()) {
                log.warn("Email to {} failed", to);
            } else {
                log.debug("Email sent successfully to {}", to);
            }

        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    private void sendSms(String to, Long facilityId, String templateKey, ApptNotificationContext ctx) {
        try {
            MessagingTemplateEntity template = templateService.templateByKey(facilityId, templateKey);
            if (template == null) {
                log.error("SMS template not found: {} for facility {}", templateKey, facilityId);
                return;
            }

            Context thymeleafContext = buildThymeleafContext(ctx);
            String content = templateEngine.process(template.getContent(), thymeleafContext);

            SmsSenderReq req = new SmsSenderReq();
            req.setTo(to);
            req.setMessage(content);

            var result = smsSender.sendSms(facilityId, req);
            if (!result.isSuccess()) {
                log.warn("SMS to {} failed", to);
            } else {
                log.debug("SMS sent successfully to {}", to);
            }

        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", to, e.getMessage());
        }
    }

    private void sendWhatsApp(String to, Long facilityId, String templateKey, ApptNotificationContext ctx) {
        try {
            MessagingTemplateEntity template = templateService.templateByKey(facilityId, templateKey);
            if (template == null) {
                log.error("WhatsApp template not found: {} for facility {}", templateKey, facilityId);
                return;
            }

            Context thymeleafContext = buildThymeleafContext(ctx);
            String content = templateEngine.process(template.getContent(), thymeleafContext);

            WhatsAppSenderReq req = new WhatsAppSenderReq();
            req.setTo(to);
            req.setMessage(content);

            var result = whatsAppSender.sendWhatsApp(facilityId, req);
            if (!result.isSuccess()) {
                log.warn("WhatsApp to {} failed", to);
            } else {
                log.debug("WhatsApp sent successfully to {}", to);
            }

        } catch (Exception e) {
            log.error("Failed to send WhatsApp to {}: {}", to, e.getMessage());
        }
    }

    private String safe(String value) {
        return templateFormatUtils.stringSafe(value);
    }

    private String formatDate(java.time.LocalDate date) {
        return templateFormatUtils.dateFormatSafe(date);
    }

    private String formatTime(java.time.LocalTime time) {
        return templateFormatUtils.timeFormatSafe(time);
    }
}

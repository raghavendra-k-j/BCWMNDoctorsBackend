package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ApptNotificationDto(
    Long apptId,
    String apptCode,
    LocalDateTime startsAt,
    LocalDateTime endsAt,
    LocalDateTime holdExpiresAt,
    Boolean isFreeAppointment,
    BigDecimal totalAmount,
    
    ConsultationMode consultationMode,
    
    Long facilityId,
    String facilityName,
    String facilityPhone,
    String facilityEmail,
    
    Long branchId,
    String branchName,
    String branchAddress,
    String branchPhone,
    
    Long doctorId,
    String doctorName,
    String doctorEmail,
    
    String patientId,
    String patientName,
    UserContactInfo patientContactInfo,
    
    Long paymentId,
    String paymentUid
) {}

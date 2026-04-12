package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.modules.appointments.config.MeetingConstants;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.ApptMeetingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.*;
import sentia.aryamba.clinic_mgmt.modules.commons.models.Actor;
import sentia.aryamba.clinic_mgmt.modules.commons.services.ActorService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository.GynaecologyRepository;
import sentia.aryamba.clinic_mgmt.modules.patientreports.repository.PatientUploadedReportRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.AppointmentTypeMasterEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.VisitHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitInternalCategory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Validated
@RequiredArgsConstructor
public class ApptDtoBuilder {

    private final ApptCancellationRepo apptCancellationRepo;
    private final ApptCancellationReasonMasterRepo apptCancellationReasonMasterRepo;
    private final ApptPersonInfoBuilder apptPersonInfoBuilder;
    private final DoctorSlotRepo doctorSlotRepo;
    private final BranchRepo branchRepo;
    private final ClinicalCategoryRepo clinicalCategoryRepo;
    private final ApptTypeRepo apptTypeRepo;
    private final ActorService actorService;
    private final ApptPaymentRepo apptPaymentRepo;
    private final ApptMeetingRepo apptMeetingRepo;
    private final MeetingParticipantRepo meetingParticipantRepo;
    private final ApptRescheduleHistoryService rescheduleHistoryService;
    private final ApptRepo apptRepo;
    private final ApptRefundRepo apptRefundRepo;
    private final ApptStatusResolver apptStatusResolver;
    private final ApptVisitRepo apptVisitRepo;
    private final VisitHistoryRepository visitHistoryRepository;
    private final GynaecologyRepository gynaecologyRepository;
    private final PatientUploadedReportRepository patientUploadedReportRepository;
    private final ApptMeetingHelper apptMeetingHelper;


    /**
     * Builds appointment details DTO from appointment entity.
     * Code Review: COMPLETED
     */
    public ApptDetails buildApptDetails(@NotNull Long apptId, CurrentActor actor) {
        ApptEntity appt = apptRepo.findById(apptId).orElse(null);
        if (appt == null) {
            throw new IllegalStateException("Appointment not found for ID: " + apptId);
        }
        return buildApptDetails(appt, actor);
    }


    /**
     * Get appointment details from appointment entity.
     * Code Review: COMPLETED
     */
    public ApptDetails buildApptDetails(@NotNull ApptEntity appt, CurrentActor actor) {
        ApptDetails apptDetails = new ApptDetails();
        LocalDateTime now = LocalDateTime.now();

        apptDetails.setApptId(appt.getApptId());
        apptDetails.setStatus(appt.getStatus());

        // Fetch payment entity for derived status computation
        ApptPaymentEntity apptPayment = null;
        if (!Boolean.TRUE.equals(appt.getIsFreeAppointment()) && appt.getApptPaymentId() != null) {
            apptPayment = apptPaymentRepo.findById(appt.getApptPaymentId()).orElse(null);
        }

        // Compute Derived Statuses
        apptDetails.setDerivedStatus(apptStatusResolver.resolveApptStatus(
                appt.getStatus(),
                appt.getHoldExpiresAt(),
                now,
                appt.getIsExpired()
        ));
        apptDetails.setDerivedPaymentStatus(apptStatusResolver.resolveApptPaymentStatus(
                appt.getHoldExpiresAt(),
                now,
                Boolean.TRUE.equals(appt.getIsFreeAppointment()),
                apptPayment != null ? apptPayment.getStatus() : null,
                apptPayment != null ? apptPayment.getRefundedAmount() : null
        ));
        apptDetails.setIsExpired(Boolean.TRUE.equals(appt.getIsExpired()));
        apptDetails.setExpiredAt(appt.getExpiredAt());

        apptDetails.setPatientInfo(apptPersonInfoBuilder.buildAndAssertPatientInfo(appt.getPatientId()));
        apptDetails.setDoctorInfo(apptPersonInfoBuilder.buildApptDoctorInfo(appt.getDoctorId()));
        apptDetails.setSlotInfo(buildSlotInfo(appt.getSlotId()));

        apptDetails.setConsultationMode(appt.getConsultationMode());
        apptDetails.setIsFreeAppointment(appt.getIsFreeAppointment());

        if (!appt.getIsFreeAppointment()) {
            apptDetails.setPaymentInfo(buildPaymentInfo(appt.getApptPaymentId(), appt.getStatus()));
        }
        if (appt.getBranchId() != null) {
            apptDetails.setBranchInfo(buildApptBranchInfo(appt.getBranchId()));
        }
        apptDetails.setMeetingDetails(buildMeetingDetails(appt.getApptId(), actor));

        apptDetails.setLastRescheduleInfo(buildLastRescheduleInfo(appt.getApptId()));
        if (ApptStatus.CANCELLED.equals(appt.getStatus())) {
            apptDetails.setCancellationInfo(buildCancellationInfo(appt.getApptId(), appt.getFacilityId()));
        }

        apptDetails.setClinicalCategory(buildClinicalCategory(appt.getClinicalCategoryId()));
        apptDetails.setApptType(buildApptType(appt.getApptTypeId()));
        apptDetails.setReason(appt.getReason());
        apptDetails.setSymptoms(appt.getSymptoms());

        apptDetails.setMedicalRecordsStatus(resolveMedicalRecordsStatus(appt.getApptId(), appt.getHasMedicalRecordsToUpload()));
        apptDetails.setCreatedAt(appt.getCreatedAt());

        apptDetails.setVisitInfo(buildApptVisitInfoIfPresent(appt.getApptId(), appt.getPatientId()));

        return apptDetails;
    }


    /**
     * Builds clinical category DTO from clinical category ID.
     * Code Review: COMPLETED
     */
    public ClinicalCategory buildClinicalCategory(@NotNull Long clinicalCategoryId) {
        ClinicalCategoryEntity clinicalCategoryEntity = clinicalCategoryRepo.findById(clinicalCategoryId).orElse(null);
        if (clinicalCategoryEntity == null) {
            throw new IllegalStateException("Clinical Category not found for ID: " + clinicalCategoryId);
        }
        ClinicalCategory clinicalCategory = new ClinicalCategory();
        clinicalCategory.setClinicalCategoryId(clinicalCategoryEntity.getClinicalCategoryId());
        clinicalCategory.setName(clinicalCategoryEntity.getName());
        return clinicalCategory;
    }

    /**
     * constructing the Appointment Type object from its ID.
     * Fetches and sets the appointment type name and ID.
     */
    public ApptType buildApptType(@NotNull Long apptTypeId) {
        AppointmentTypeMasterEntity apptTypeEntity = apptTypeRepo.findById(apptTypeId).orElse(null);
        if (apptTypeEntity == null) {
            throw new IllegalStateException("Appointment Type not found for ID: " + apptTypeId);
        }
        ApptType apptType = new ApptType();
        apptType.setApptTypeId(apptTypeEntity.getId());
        apptType.setName(apptTypeEntity.getName());
        return apptType;
    }


    /**
     * Builds appointment slot info DTO from slot ID.
     * Code Review: COMPLETED
     */
    public ApptSlotInfo buildSlotInfo(@NotNull Long slotId) {
        Optional<DoctorSlotEntity> slotOpt = doctorSlotRepo.findById(slotId);
        if (slotOpt.isEmpty()) {
            throw new IllegalStateException("Slot not found for ID: " + slotId);
        }
        return buildSlotInfo(slotOpt.get());
    }

    /**
     * Builds appointment slot info DTO from doctor slot entity.
     * Code Review: COMPLETED
     */
    public ApptSlotInfo buildSlotInfo(@NotNull DoctorSlotEntity doctorSlotEntity) {
        ApptSlotInfo slotInfo = new ApptSlotInfo();
        slotInfo.setSlotId(doctorSlotEntity.getSlotId());
        slotInfo.setStartsAt(doctorSlotEntity.getStartsAt());
        slotInfo.setEndsAt(doctorSlotEntity.getEndsAt());
        if (doctorSlotEntity.getHoldExpiresAt() != null) {
            LocalDateTime now = LocalDateTime.now();
            slotInfo.setIsHoldExpired(now.isAfter(doctorSlotEntity.getHoldExpiresAt()));
            slotInfo.setHoldExpiresAt(doctorSlotEntity.getHoldExpiresAt());
        }
        return slotInfo;
    }


    /**
     * Builds appointment branch info DTO from branch entity.
     * Code Review: COMPLETED
     */
    public ApptBranchInfo buildApptBranchInfo(@NotNull BranchEntity branchEntity) {
        ApptBranchInfo branchInfo = new ApptBranchInfo();
        branchInfo.setBranchId(branchEntity.getBranchId());
        branchInfo.setFacilityId(branchEntity.getFacilityId());
        branchInfo.setName(branchEntity.getName());
        return branchInfo;
    }

    /**
     * Builds appointment branch info DTO from branch ID.
     * Code Review: COMPLETED
     */
    private ApptBranchInfo buildApptBranchInfo(@NotNull Long branchId) {
        BranchEntity branchEntity = branchRepo.findById(branchId).orElseThrow(() -> new IllegalStateException("Branch not found with ID: " + branchId));
        return buildApptBranchInfo(branchEntity);
    }


    /**
     * Builds appointment cancellation info DTO from appointment entity.
     * Code Review: COMPLETED
     */
    public ApptCancellationInfo buildCancellationInfo(@NotNull Long apptId, @NotNull Long facilityId) {
        var cancellationOpt = apptCancellationRepo.findByApptId(apptId);
        if (cancellationOpt.isEmpty()) {
            throw new IllegalStateException("Cancellation info not found for cancelled appointment with ID: " + apptId);
        }
        ApptCancellationEntity entity = cancellationOpt.get();
        ApptCancellationInfo cancellationInfo = new ApptCancellationInfo();
        cancellationInfo.setReasonCode(entity.getApptCancellationReasonCode());
        if (entity.getApptCancellationReasonCode() != null) {
            var apptCancellationReasonOpt = apptCancellationReasonMasterRepo.findByFacilityIdAndApptCancellationReasonCodeAndIsActiveTrue(
                    facilityId,
                    entity.getApptCancellationReasonCode()
            );
            apptCancellationReasonOpt.ifPresent(apptCancellationReasonMasterEntity -> cancellationInfo.setReasonLabel(apptCancellationReasonMasterEntity.getLabel()));
        }
        cancellationInfo.setCancellationReason(entity.getCancellationReason());
        cancellationInfo.setCanceledAt(entity.getCreatedAt());
        cancellationInfo.setIsSystemInitiated(entity.getIsSystemInitiated());
        if (!entity.getIsSystemInitiated()) {
            Actor cancelledBy = actorService.getActor(entity.getCreatedByUserType(), entity.getCancelledBy());
            cancellationInfo.setCancelledBy(cancelledBy);
        }
        return cancellationInfo;
    }


    /**
     * Builds appointment refund info DTO from cancellation entity.
     * Code Review: COMPLETED
     */
    private ApptRefundInfo buildRefundInfo(@NotNull ApptCancellationEntity cancellation) {
        ApptRefundInfo info = new ApptRefundInfo();
        info.setRefundTier(cancellation.getRefundTier());
        info.setRefundPercentage(cancellation.getRefundPercentage());
        info.setCalculatedRefundAmount(cancellation.getCalculatedRefundAmount());
        info.setRefundAmount(cancellation.getRefundAmount());
        info.setRefundStatus(cancellation.getRefundStatus());
        info.setIneligibleReason(cancellation.getIneligibleReason());

        if (cancellation.getApptPgRefundId() != null) {
            apptRefundRepo.findById(cancellation.getApptPgRefundId()).ifPresent(refundEntity -> info.setPgRefundId(refundEntity.getPgRefundId()));
        }

        if (cancellation.getRefundedAt() != null) {
            info.setRefundedAt(cancellation.getRefundedAt());
        }
        info.setPgFeeAbsorbed(cancellation.getPgFeeAbsorbed());
        return info;
    }

    /**
     * Builds appointment payment info DTO from appointment payment entity and optional cancellation entity.
     * Code Review: COMPLETED
     */
    private ApptPaymentInfo buildPaymentInfo(@NotNull Long apptPaymentId, @NotNull ApptStatus apptStatus) {
        ApptPaymentEntity apptPayment = apptPaymentRepo.findById(apptPaymentId).orElse(null);
        if (apptPayment == null) {
            throw new IllegalStateException("Appointment Payment not found with ID: " + apptPaymentId);
        }
        ApptCancellationEntity cancellation = null;
        if (ApptStatus.CANCELLED.equals(apptStatus)) {
            cancellation = apptCancellationRepo.findByApptId(apptPayment.getApptId()).orElse(null);
        }
        return buildApptPaymentInfo(apptPayment, cancellation);
    }


    public ApptPaymentInfo buildApptPaymentInfo(@NotNull Long apptPaymentId, @NotNull ApptStatus apptStatus) {
        ApptPaymentEntity apptPayment = apptPaymentRepo.findById(apptPaymentId).orElse(null);
        if (apptPayment == null) {
            throw new IllegalStateException("Appointment Payment not found with ID: " + apptPaymentId);
        }
        ApptCancellationEntity cancellation = null;
        if (ApptStatus.CANCELLED.equals(apptStatus)) {
            cancellation = apptCancellationRepo.findByApptId(apptPayment.getApptId()).orElse(null);
        }
        return buildApptPaymentInfo(apptPayment, cancellation);
    }


    /**
     * Code Review: COMPLETED
     */
    public ApptPaymentInfo buildApptPaymentInfo(@NotNull ApptPaymentEntity apptPayment, ApptCancellationEntity cancellation) {
        ApptPaymentInfo paymentInfo = new ApptPaymentInfo();

        paymentInfo.setApptPaymentId(apptPayment.getApptPaymentId());
        paymentInfo.setApptId(apptPayment.getApptId());

        paymentInfo.setStatus(apptPayment.getStatus());

        paymentInfo.setTotalAmount(apptPayment.getTotalAmount());
        paymentInfo.setPgFee(apptPayment.getPgFee());
        paymentInfo.setNetAmount(apptPayment.getNetAmount());

        paymentInfo.setIsPaymentReceived(apptPayment.getIsPaymentReceived());
        paymentInfo.setIsPaymentApproved(apptPayment.getIsPaymentApproved());
        paymentInfo.setIsPaymentReceivedPostCancel(apptPayment.getIsPaymentReceivedPostCancel());

        paymentInfo.setPgOrderId(apptPayment.getPgOrderId());
        paymentInfo.setPgPaymentId(apptPayment.getPgPaymentId());
        paymentInfo.setLastPgSyncedAt(apptPayment.getLastPgSyncedAt());
        paymentInfo.setPaidAt(apptPayment.getPaidAt());
        paymentInfo.setNeedsHumanReview(apptPayment.getNeedsHumanReview());
        paymentInfo.setHumanReviewReason(apptPayment.getHumanReviewReason());

        // Populate refund info if exists
        if (cancellation != null && apptPayment.getStatus().equals(ApptPaymentStatus.SUCCESS)) {
            ApptRefundInfo refundInfo = buildRefundInfo(cancellation);
            paymentInfo.setRefundInfo(refundInfo);
        }

        return paymentInfo;
    }


    /**
     * Builds appointment meeting details DTO with password visibility based on actor role.
     * Code Review: COMPLETED
     */
    public ApptMeetingDetails buildMeetingDetails(@NotNull Long apptId, CurrentActor actor) {
        ApptMeetingEntity apptMeetingEntity = apptMeetingRepo.findByApptId(apptId).orElse(null);
        if (apptMeetingEntity == null) return null;

        // Fetch Appointment context for ownership checks
        ApptEntity appt = apptRepo.findById(apptId).orElse(null);
        if (appt == null) {
            String error = String.format(
                    "Appointment with id %d not found while building meeting details for appt meeting id %s",
                    apptId,
                    apptMeetingEntity.getApptMeetingId()
            );
            throw new DataIntegrityException(error);
        }

        ApptMeetingDetails meetingDetails = new ApptMeetingDetails();
        meetingDetails.setApptMeetingId(apptMeetingEntity.getApptMeetingId());
        meetingDetails.setApptId(apptMeetingEntity.getApptId());

        // Fetch all participants
        var participants = meetingParticipantRepo.findAllByApptMeetingId(apptMeetingEntity.getApptMeetingId());
        List<MeetingParticipantInfo> participantInfoList = new ArrayList<>();

        boolean isDoctorOwner = actor != null && UserType.STAFF.equals(actor.getType()) && actor.getActorId().equals(appt.getDoctorId().toString());
        boolean isPatientOwner = actor != null && UserType.PATIENT.equals(actor.getType()) && actor.getActorId().equals(appt.getPatientId());

        for (MeetingParticipantEntity p : participants) {
            MeetingParticipantInfo info = new MeetingParticipantInfo();
            info.setMeetingParticipantId(p.getMeetingParticipantId());
            if (p.getUserType() == null) {
                info.setName(p.getGuestName());
            } else if (UserType.STAFF.equals(p.getUserType())) {
                ApptDoctorInfo doctorInfo = apptPersonInfoBuilder.buildApptDoctorInfo(Long.valueOf(p.getUserId()));
                if (doctorInfo != null) {
                    String name = String.format("%s %s %s",
                            doctorInfo.getSalutation() != null ? doctorInfo.getSalutation() : "",
                            doctorInfo.getFirstName() != null ? doctorInfo.getFirstName() : "",
                            doctorInfo.getLastName() != null ? doctorInfo.getLastName() : "").trim().replaceAll("\\s+", " ");
                    info.setName(name);
                }
            } else if (UserType.PATIENT.equals(p.getUserType())) {
                ApptPatientInfo patientInfo = apptPersonInfoBuilder.buildApptPatientInfo(p.getUserId());
                info.setName(patientInfo.getName());
            }
            info.setUserType(p.getUserType());
            info.setJoinedAt(p.getJoinedAt());

            // Set presence location based on last active time and threshold
            LocalDateTime presenceThreshold = LocalDateTime.now().minusSeconds(MeetingConstants.PRESENCE_THRESHOLD_SECONDS);
            PresenceLocation effectiveLocation;
            if (p.getLastActiveAt() != null && p.getLastActiveAt().isAfter(presenceThreshold)) {
                effectiveLocation = p.getPresenceLocation();
            } else {
                effectiveLocation = PresenceLocation.OFFLINE;
            }
            info.setPresenceLocation(effectiveLocation);

            // Password Visibility Logic
            if (isDoctorOwner) {
                // Doctor sees EVERYONE'S password
                info.setPassword(p.getPassword());
            } else if (isPatientOwner) {
                // Patient sees ONLY their own password
                if (UserType.PATIENT.equals(p.getUserType()) && p.getUserId().equals(actor.getActorId())) {
                    info.setPassword(p.getPassword());
                } else {
                    info.setPassword(null);
                }
            } else {
                // Anyone else (e.g. admin viewing details, or unauthenticated context) sees NO passwords
                info.setPassword(null);
            }

            participantInfoList.add(info);
        }
        meetingDetails.setParticipants(participantInfoList);

        // Compute meeting status fields using helper
        LocalDateTime startedAt = apptMeetingEntity.getStartedAt();
        meetingDetails.setIsStarted(startedAt != null);
        meetingDetails.setStartedAt(startedAt);
        meetingDetails.setIsLiveNow(apptMeetingHelper.isMeetingLiveNow(apptMeetingEntity.getApptMeetingId()));

        return meetingDetails;
    }

    /**
     * Builds last reschedule info.
     * Code Review: COMPLETED
     */
    public LastRescheduleInfo buildLastRescheduleInfo(@NotNull Long apptId) {
        return rescheduleHistoryService.getLastRescheduleInfo(apptId);
    }


    /**
     * Resolves medical records status based on whether records need to be uploaded
     * and if any active reports exist for the appointment.
     * Code Review: COMPLETED
     */
    public MedicalRecordsStatus resolveMedicalRecordsStatus(Long apptId, Boolean hasMedicalRecordsToUpload) {
        long count = patientUploadedReportRepository.countByAppointmentIdAndIsActiveTrue(apptId);
        if (count > 0) {
            return MedicalRecordsStatus.UPLOADED;
        }
        if (Boolean.TRUE.equals(hasMedicalRecordsToUpload)) {
            return MedicalRecordsStatus.PENDING;
        }
        return MedicalRecordsStatus.NO;
    }

    /**
     * Builds appointment visit info DTO.
     */
    public ApptVisitInfo buildApptVisitInfoIfPresent(Long apptId, String patientId) {
        Optional<ApptVisitEntity> visitOpt = apptVisitRepo.findByApptId(apptId);
        if (visitOpt.isEmpty()) {
            return null;
        }

        ApptVisitEntity visitEntity = visitOpt.get();

        ApptVisitInfo visitInfo = new ApptVisitInfo();
        visitInfo.setApptVisitId(visitEntity.getApptVisitId());
        visitInfo.setApptId(visitEntity.getApptId());
        visitInfo.setVisitInternalCategory(visitEntity.getVisitInternalCategory());
        visitInfo.setCreatedAt(visitEntity.getCreatedAt());

        if (visitEntity.getVisitInternalCategory() == VisitInternalCategory.ANC_PNC) {
            int visitId = visitEntity.getVisitId().intValue();
            visitInfo.setVisitId((long) visitId);
            var visitHistory = visitHistoryRepository.findByPatientIdAndVisitId(patientId, visitId);
            if (visitHistory != null) {
                visitInfo.setComplaints(visitHistory.getComplaints());
            }
        } else if (visitEntity.getVisitInternalCategory() == VisitInternalCategory.GYNAE) {
            int visitId = visitEntity.getVisitId().intValue();
            visitInfo.setVisitId((long) visitId);
            var gynaeVisit = gynaecologyRepository.findByPatientIdAndVisitId(patientId, visitId);
            if (gynaeVisit != null) {
                visitInfo.setComplaints(gynaeVisit.getPresentComplaints());
            }
        }

        return visitInfo;
    }
}

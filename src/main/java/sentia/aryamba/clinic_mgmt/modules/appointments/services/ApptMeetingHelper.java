package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.aventrix.jnanoid.jnanoid.NanoIdUtils;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptMeetingDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;

/**
 * Helper service for managing appointment meetings.
 * Code Review: COMPLETED
 */
@Service
@Validated
@RequiredArgsConstructor
public class ApptMeetingHelper {

    private final ApptMeetingRepo apptMeetingRepo;

    private static final char[] ALLOWED_CHARS = "0123456789abcdefghijklmnopqrstuvwxyz".toCharArray();
    private static final char[] PASSWORD_ALLOWED_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
    private static final int ID_LENGTH = 10;
    private static final int PASSWORD_LENGTH = 8;
    private static final Random RANDOM = new SecureRandom();

    //#region Generate Meeting ID and Password

    /**
     * Generates a unique, secure 10-character identifier for an appointment meeting.
     * Code Review: COMPLETED
     */
    public String generateMeetingId() {
        String rawId = NanoIdUtils.randomNanoId(RANDOM, ALLOWED_CHARS, ID_LENGTH);
        // Format as xxx-xxxx-xxx for better readability
        return rawId.substring(0, 3) + "-" + rawId.substring(3, 7) + "-" + rawId.substring(7, 10);
    }

    /**
     * Generates an 8-character alphanumeric password for meeting participant authentication.
     * Code Review: COMPLETED
     */
    public String generateParticipantPassword() {
        return NanoIdUtils.randomNanoId(RANDOM, PASSWORD_ALLOWED_CHARS, PASSWORD_LENGTH);
    }

    //#endregion

    //#region DTO Construction

    /**
     * Constructs the ApptMeetingDto from entity and participant list.
     * Validates that exactly one Staff and one Patient exist.
     * Code Review: COMPLETED
     */
    public ApptMeetingDto buildApptMeetingDto(@NotNull ApptMeetingEntity meetingEntity, @NotNull List<MeetingParticipantEntity> participants) {
        MeetingParticipantEntity staffParticipant = null;
        MeetingParticipantEntity patientParticipant = null;
        List<MeetingParticipantEntity> guestParticipants = new ArrayList<>();

        for (MeetingParticipantEntity participant : participants) {
            // Null user type is treated as guest
            if (participant.getUserType() == null) {
                guestParticipants.add(participant);
                continue;
            }

            switch (participant.getUserType()) {
                case STAFF -> {
                    if (staffParticipant != null) {
                        throw new DataIntegrityException("Data integrity error: Multiple STAFF participants found. Only one is allowed.")
                                .addDataItem("apptMeetingId", meetingEntity.getApptMeetingId());
                    }
                    staffParticipant = participant;
                }
                case PATIENT -> {
                    if (patientParticipant != null) {
                        throw new DataIntegrityException("Data integrity error: Multiple PATIENT participants found. Only one is allowed.")
                                .addDataItem("apptMeetingId", meetingEntity.getApptMeetingId());
                    }
                    patientParticipant = participant;
                }
                default -> guestParticipants.add(participant);
            }
        }

        // Final validation to ensure required participants are present
        if (staffParticipant == null || patientParticipant == null) {
            throw new DataIntegrityException("Invalid meeting data: Missing required STAFF or PATIENT participant.")
                    .addDataItem("apptMeetingId", meetingEntity.getApptMeetingId());
        }

        return new ApptMeetingDto(meetingEntity, staffParticipant, patientParticipant, guestParticipants);
    }

    //#endregion

    //#region Participant Management

    /**
     * Get the ApptMeetingEntity by appointment ID or throw if not found.
     * Code Review: COMPLETED
     */
    public ApptMeetingEntity getApptMeetingByApptIdOrThrowDataIntegrityException(@NotNull Long apptId) {
        return apptMeetingRepo.findByApptId(apptId).orElseThrow(() -> {
            var ex = new DataIntegrityException("Appointment meeting not found for the given appointment ID.");
            ex.addDataItem("apptId", apptId);
            return ex;
        });
    }
}
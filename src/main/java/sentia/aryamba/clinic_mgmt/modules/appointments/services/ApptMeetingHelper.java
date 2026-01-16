package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import com.aventrix.jnanoid.jnanoid.NanoIdUtils;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Random;

@Component
public class ApptMeetingHelper {

    private static final char[] ALLOWED_CHARS = "0123456789abcdefghijklmnopqrstuvwxyz".toCharArray();
    private static final int ID_LENGTH = 10;
    private static final int PASSWORD_LENGTH = 8;
    private static final Random RANDOM = new SecureRandom();

    //#region Public Methods

    /**
      * Generates a unique, secure 10-character identifier for an appointment meeting.
     */
    public String generateMeetingUid() {
        // Generate a cryptographically secure random NanoId
        String rawId = NanoIdUtils.randomNanoId(
                RANDOM,
                ALLOWED_CHARS,
                ID_LENGTH
        );

        // Format as xxx-xxxx-xxx for better readability
        return rawId.substring(0, 3) + "-" + rawId.substring(3, 7) + "-" + rawId.substring(7, 10);
    }

    /**
     * Generates an 8-character alphanumeric password for meeting participant authentication.
     */
    public String generateParticipantPassword() {
        return NanoIdUtils.randomNanoId(RANDOM, ALLOWED_CHARS, PASSWORD_LENGTH);
    }

    //#endregion
}
package sentia.aryamba.clinic_mgmt.modules.session.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


/**
 * DTO for representing consent acceptance status.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ConsentAcceptance {

    /**
     * Current version of the consent document.
     */
    private Integer currentDocumentVersion;

    /**
     * Indicates if user has accepted consent.
     */
    private Boolean consentAccepted;

    /**
     * Version of consent document accepted by user.
     */
    private Integer userAcceptedVersion;

    /**
     * Timestamp when consent was accepted.
     */
    private LocalDateTime consentAcceptedAt;

    /**
     * Metadata about when/how consent was accepted (IP, User-Agent, etc.)
     */
    private Map<String, Object> consentAcceptedMetaData;


    /**
     * Determines if the user needs to accept the consent document.
     */
    @JsonIgnore
    public boolean needsAcceptance() {
        if (currentDocumentVersion == null) {
            // If there's no current document version, no acceptance is needed
            return false;
        }
        if (userAcceptedVersion == null) {
            // If the user has never accepted any version, acceptance is needed
            return true;
        }
        // Acceptance is needed if the user's accepted version is less than the current document version
        return userAcceptedVersion < currentDocumentVersion;
    }
}
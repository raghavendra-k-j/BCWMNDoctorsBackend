package sentia.aryamba.clinic_mgmt.modules.session.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ConsentAcceptance {
    private Integer currentDocumentVersion;
    private Integer userAcceptedVersion;

    @JsonIgnore
    public boolean needsAcceptance(ConsentAcceptance other) {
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
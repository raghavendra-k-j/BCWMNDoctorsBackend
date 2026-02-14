package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response model for patient self-registration.
 * Contains patient details along with the account setup URL.
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PatientSignUpResponse {
    private PatientDetails patientDetails;
    private String tokenLoginUrl;
}

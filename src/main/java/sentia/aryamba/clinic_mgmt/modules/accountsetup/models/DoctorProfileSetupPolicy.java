package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.AspectRatio;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DoctorProfileSetupPolicy {

    /**
     * Weather doctor profile setup is enabled or not
     * If not enabled, users won't be prompted for doctor profile setup during account setup
     */
    private Boolean enabled;

    /***
     * Weather doctor profile setup is required or not
     * If required, users must complete their doctor profile to complete account setup
     * If not required, users can skip doctor profile setup during account setup
     * */
    private Boolean required;


    /**
     * Max file size in bytes for profile picture upload
     */
    private long registrationCertificateMaxFileSizeInBytes;

    /**
     * Allowed file extensions for registration certificate upload
     */
    private List<String> registrationCertificateAllowedExtensions;

    /**
     * Allowed file extensions for digital signature upload
     */
    private List<String> digitalSignatureAllowedExtensions;

    /**
     * Max file size in bytes for digital signature upload
     */
    private long digitalSignatureMaxFileSizeInBytes;

    /**
     * Weather registration certificate is required for doctor profile setup
     */
    private boolean registrationCertificateRequired;

    /**
     * Weather digital signature is required for doctor profile setup
     */
    private boolean digitalSignatureRequired;

    /**
     * Aspect Ratio of the Digital Signature
     */
    private AspectRatio digitalSignatureAspectRatio;
}

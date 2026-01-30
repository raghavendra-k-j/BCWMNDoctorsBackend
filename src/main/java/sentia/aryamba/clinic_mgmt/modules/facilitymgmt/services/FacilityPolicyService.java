package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.FacilityConfig;
import sentia.aryamba.clinic_mgmt.modules.commons.models.CommonFormPolicy;
import sentia.aryamba.clinic_mgmt.modules.commons.models.ImageUploadPolicy;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.config.BranchConfig;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.BranchUpsertPolicy;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityUpsertPolicy;

/* 
 * Code Review: COMPLETED
*/
@Service
@RequiredArgsConstructor
public class FacilityPolicyService {

    private final FacilityConfig facilityConfig;
    private final BranchConfig branchConfig;

    /**
     * Get the facility upsert policy
     * Code Review: COMPLETED
     */
    public FacilityUpsertPolicy getFacilityUpsertPolicy() {
        FacilityUpsertPolicy upsertPolicy = new FacilityUpsertPolicy();
        upsertPolicy.setLogoUploadPolicy(getFacilityLogoPolicy());
        upsertPolicy.setCommonFormPolicy(new CommonFormPolicy());
        return upsertPolicy;
    }

    /**
     * Get the branch upsert policy
     * Code Review: COMPLETED
     */
    public BranchUpsertPolicy getBranchUpsertPolicy() {
        BranchUpsertPolicy upsertPolicy = new BranchUpsertPolicy();
        upsertPolicy.setLogoUploadPolicy(getBranchLogoPolicy());
        upsertPolicy.setCommonFormPolicy(new CommonFormPolicy());
        return upsertPolicy;
    }

    /**
     * Code Review: COMPLETED
     */
    private ImageUploadPolicy getFacilityLogoPolicy() {
        return ImageUploadPolicy.builder()
                .maxFileSize(facilityConfig.getLogoMaxFileSize().toString())
                .supportedExtensions(facilityConfig.getLogoAllowedExtensions())
                .aspectRatio(facilityConfig.getLogoAspectRatio())
                .build();
    }

    /**
     * Code Review: COMPLETED
     */
    private ImageUploadPolicy getBranchLogoPolicy() {
        return ImageUploadPolicy.builder()
                .maxFileSize(branchConfig.getLogoMaxFileSize().toString())
                .supportedExtensions(branchConfig.getLogoAllowedExtensions())
                .aspectRatio(branchConfig.getLogoAspectRatio())
                .build();
    }
}
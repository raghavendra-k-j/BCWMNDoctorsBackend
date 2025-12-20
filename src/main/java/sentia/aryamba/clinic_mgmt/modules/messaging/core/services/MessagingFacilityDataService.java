package sentia.aryamba.clinic_mgmt.modules.messaging.core.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;

import java.util.HashMap;
import java.util.Map;

/**
 * Service responsible for
 * - fetching facility data to be used in email templates.
 */
@Service
@RequiredArgsConstructor
public class MessagingFacilityDataService {

    private final FacilityRepo facilityRepo;

    /**
     * Generates a context map containing facility information for email templates.
     *
     * @param facilityId The ID of the facility.
     * @return A Map containing facility data (e.g., facilityName).
     */
    public Map<String, Object> getEmailContext(Long facilityId) {
        FacilityEntity facilityEntity = facilityRepo.findById(facilityId).orElse(null);
        Map<String, Object> context = new HashMap<>();
        if (facilityEntity == null) {
            throw new RuntimeException("Facility not found with id: " + facilityId);
        }
        context.put("facility.name", facilityEntity.getName());
        return context;
    }
}

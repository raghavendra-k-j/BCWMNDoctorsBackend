package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.models.NotificationChannelDetails;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Responsible for building {@link FacilityDetails} DTO from {@link FacilityEntity}
 */
@Service
@RequiredArgsConstructor
public class FacilityDetailsHelper {

    private final FacilityRepo facilityRepo;

    /**
     * Build a {@link FacilityDetails} from the provided facility id by loading the entity
     * or return null if id is null or not found.
     */
    public FacilityDetails buildFacilityDetailsFromId(Long facilityId) {
        if (facilityId == null) return null;
        Optional<FacilityEntity> facilityOpt = facilityRepo.findById(facilityId);
        return buildFacilityDetailsFromEntity(facilityOpt.orElse(null));
    }

    /**
     * Build a {@link FacilityDetails} from the provided {@link FacilityEntity} instance.
     */
    public FacilityDetails buildFacilityDetailsFromEntity(FacilityEntity entity) {
        if (entity == null) return null;

        FacilityDetails details = new FacilityDetails();

        // IDs
        details.setFacilityId(entity.getFacilityId());
        details.setFacilityCode(entity.getFacilityCode());

        // Basic Info
        details.setName(entity.getName());
        details.setType(entity.getType());
        details.setLogoUrl(entity.getLogoUrl());

        // Address Info
        details.setAddressLine1(entity.getAddressLine1());
        details.setAddressLandmark(entity.getAddressLandmark());
        details.setCity(entity.getCity());
        details.setState(entity.getState());
        details.setPincode(entity.getPincode());
        details.setCountry(entity.getCountry());

        // Contact Info
        details.setPhone(entity.getPhone());
        details.setEmail(entity.getEmail());
        details.setWebsite(entity.getWebsite());
        details.setTeleconsultationPhone(entity.getTeleconsultationPhone());

        return details;
    }


    public FacilityDetails buildNotificationChannelDetailsFromId(Long facilityId) {
        if (facilityId == null) {
            return null;
        }
        Optional<FacilityEntity> notificationChannelOpt = facilityRepo.findTopByFacilityId(facilityId);
        return buildNotificationChannelDetailsFromEntity(notificationChannelOpt.orElse(null));
    }

    public FacilityDetails buildNotificationChannelDetailsFromEntity(FacilityEntity entity) {
        if (entity == null) {
            return null;
        }
        FacilityDetails details = new FacilityDetails();

        // IDs
        details.setFacilityId(entity.getFacilityId());
        details.setFacilityCode(entity.getFacilityCode());

        // Basic Info
        details.setName(entity.getName());
        details.setType(entity.getType());
        details.setLogoUrl(entity.getLogoUrl());

        // Address Info
        details.setAddressLine1(entity.getAddressLine1());
        details.setAddressLandmark(entity.getAddressLandmark());
        details.setCity(entity.getCity());
        details.setState(entity.getState());
        details.setPincode(entity.getPincode());
        details.setCountry(entity.getCountry());

        // Contact Info
        details.setPhone(entity.getPhone());
        details.setEmail(entity.getEmail());
        details.setWebsite(entity.getWebsite());
        details.setTeleconsultationPhone(entity.getTeleconsultationPhone());



       /* // Audit Info
        details.setCreatedAt(entity.getCreatedDate());
        details.setUpdatedAt(entity.getUpdatedDate());

        Long createdById = entity.getCreatedBy();
        Long updatedById = entity.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);
        var actors = staffActorService.findAllByIds(actorIds);

        details.setCreator(createdById != null ? actors.get(createdById) : null);
        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);*/

        return details;
    }
}

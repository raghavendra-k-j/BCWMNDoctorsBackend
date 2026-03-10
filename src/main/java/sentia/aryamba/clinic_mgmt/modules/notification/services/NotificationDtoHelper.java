package sentia.aryamba.clinic_mgmt.modules.notification.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationBaseDto;

import java.time.Year;


/**
 * Service file for building the base notification dto
 * Code Review: COMPLETED
 * */
@Service
@RequiredArgsConstructor
@Validated
public class NotificationDtoHelper {

    private final FacilityRepo facilityRepo;

    /**
     * Builds the base dto required for all notifications
     * Code Review: COMPLETED
     * TODO: Implement caching since this info changes very rarely and is used in all notifications
     */
    public NotificationBaseDto buildBaseDto(@NotNull Long facilityId) {
        var facility = facilityRepo.findById(facilityId).orElseThrow();
        var baseDto = new NotificationBaseDto();
        baseDto.setFacilityName(facility.getName());
        baseDto.setFacilityWebsiteLabel(facility.getWebsite());
        baseDto.setFacilityWebsiteLink(facility.getWebsite());
        baseDto.setSupportEmailLabel(facility.getEmail());
        baseDto.setSupportEmailLink("mailto:" + facility.getEmail());
        baseDto.setSupportPhoneLabel(facility.getContactNumber());
        baseDto.setSupportPhoneLink("tel:" + facility.getContactNumber());
        baseDto.setCurrentYear(Year.now().getValue());
        return baseDto;
    }

}

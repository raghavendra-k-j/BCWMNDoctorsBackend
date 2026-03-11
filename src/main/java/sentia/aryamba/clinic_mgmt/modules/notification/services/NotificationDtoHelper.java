package sentia.aryamba.clinic_mgmt.modules.notification.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationBaseDto;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;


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
     *
     * @param facilityId The facility ID to fetch details for
     * @return {@link NotificationBaseDto} populated with facility details and contact info
     */
    public NotificationBaseDto buildBaseDto(@NotNull Long facilityId) {
        var facility = facilityRepo.findById(facilityId).orElseThrow();
        var baseDto = new NotificationBaseDto();
        baseDto.setFacilityName(facility.getName());
        baseDto.setFacilityWebsiteLabel(facility.getWebsite());
        baseDto.setFacilityWebsiteLink(facility.getWebsite());
        baseDto.setSupportEmailLabel(facility.getEmail());
        baseDto.setSupportEmailLink("mailto:" + facility.getEmail());
        List<String> phoneNumbers = new ArrayList<>();
        if (facility.getContactNumber() != null) {
            phoneNumbers.add(facility.getContactNumber());
        }
        baseDto.setSupportPhoneNumbers(phoneNumbers);
        baseDto.setCurrentYear(Year.now().getValue());
        return baseDto;
    }

}

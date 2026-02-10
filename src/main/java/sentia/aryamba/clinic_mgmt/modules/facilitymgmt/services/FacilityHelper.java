package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MFacilityMgmt;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;

@Service
@RequiredArgsConstructor
public class FacilityHelper {

    private final FacilityRepo facilityRepo;
    private final AppMessageSource ms;

    /**
     * Fetches facility by ID with existence and active status validation.
     * Code Review: COMPLETED
     */
    public FacilityEntity fetchAndAssertFacilityActive(@NotNull Long facilityId, String errorTitle) {
        FacilityEntity facility = facilityRepo.findById(facilityId)
                .orElseThrow(() -> HttpException.fromError(
                        errorTitle,
                        HttpError.notFound(ms.get(MFacilityMgmt.common_facility_not_found_details))
                ));
        if (Boolean.FALSE.equals(facility.getIsActive())) {
            throw HttpException.fromError(
                    errorTitle,
                    HttpError.conflict(ms.get(MFacilityMgmt.common_facility_not_active_detail))
            );
        }
        return facility;
    }
}

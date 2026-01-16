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
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

@Service
@RequiredArgsConstructor
public class FacilityHelper {

    private final FacilityRepo facilityRepo;
    private final AppMessageSource ms;

    public FacilityEntity findById(Long facilityId) {
        if (facilityId == null) {
            return null;
        }
        return facilityRepo.findById(facilityId).orElse(null);
    }

    public FacilityEntity findByIdAndScope(CurrentStaff actor, Long facilityId) {
        if (facilityId == null || actor == null) {
            return null;
        }
        if (!facilityId.equals(actor.getFacilityId())) {
            return null;
        }
        return facilityRepo.findById(facilityId).orElse(null);
    }

    public FacilityEntity findByIdAndScopeOrThrow(CurrentStaff actor, Long facilityId) {
        FacilityEntity facility = findByIdAndScope(actor, facilityId);
        if (facility == null) {
            HttpError error = HttpError.notFound(ms.get(MFacilityMgmt.facility_not_found_title), ms.get(MFacilityMgmt.facility_not_found_details));
            throw HttpException.fromError(error);
        }
        return facility;
    }

    /**
     * Fetches facility by ID with existence and active status validation.
     */
    public FacilityEntity getActiveFacilityOrThrow(@NotNull Long facilityId) {
        FacilityEntity facility = facilityRepo.findById(facilityId)
                .orElseThrow(() -> HttpException.fromError(
                        ms.get(MFacilityMgmt.facility_not_found_title),
                        HttpError.notFound(ms.get(MFacilityMgmt.facility_not_found_details))
                ));

        if (Boolean.FALSE.equals(facility.getIsActive())) {
            throw HttpException.fromError(
                    ms.get(MFacilityMgmt.common_facility_not_active_title),
                    HttpError.conflict(ms.get(MFacilityMgmt.common_facility_not_active_detail))
            );
        }

        return facility;
    }


}

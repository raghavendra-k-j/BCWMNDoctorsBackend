package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MNotificationChannel;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilitySearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.specification.FacilitySpecification;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.io.IOException;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class FacilityDetailsService {

    private final FacilityDetailsHelper helper;
    private final StaffAccessService staffActorService;
    private final FacilityRepo facilityRepo;
    private final AuditHelperService auditHelperService;
    private final FacilityHelper facilityHelper;
    private final AppMessageSource ms;
    private final FileStorageService fileStorageService;



    public FacilityDetails buildFacilityDetailsFromId(@NotNull CurrentStaff actor, @NotNull Long facilityId) {
        // Check Permission
        staffActorService.checkPermission(actor, Permissions.FACILITY_SETTINGS_VIEW);

        // Build and return Facility Details
        return helper.buildFacilityDetailsFromId(facilityId);
    }


    public Page<FacilityEntity> searchReports(
            FacilitySearchRequest request
    ) {

        Sort sort = Sort.by(
                request.getSortDirection().equalsIgnoreCase("ASC")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC,
                request.getSortBy()
        );

        Pageable pageable = PageRequest.of(
                request.getPage(),
                request.getSize(),
                sort
        );

        Specification<FacilityEntity> spec =
                FacilitySpecification.build( request);

        return facilityRepo.findAll(spec, pageable);
    }


    /**
     * Deactivate the notification channel by code
     */
    @Transactional
    public FacilityDetails deactivateNotificationChannel(@NotNull CurrentStaff actor, @NotNull Long facilityId) {
        // Permission Check
        staffActorService.checkPermission(actor, Permissions.FACILITY_SETTINGS_EDIT);

        // Sanitize reason
//        reason = StringUtils.trimToNull(reason);

        performValidationforDeactivation(facilityId);

        // Fetch notification channel
        var notificationChannelEntity = facilityHelper.findByIdAndScopeOrThrow(actor, facilityId);

        // If already inactive, silently return notification channel details
        if (Boolean.FALSE.equals(notificationChannelEntity.getIsActive())) {
            return helper.buildNotificationChannelDetailsFromId(notificationChannelEntity.getFacilityId());
        }

        // Clone old entity for audit
        FacilityEntity oldEntity = notificationChannelEntity.clone();

        // Deactivate
        LocalDateTime now = LocalDateTime.now();
        notificationChannelEntity.setIsActive(false);
        notificationChannelEntity.setInactivatedAt(now);
//        notificationChannelEntity.setInActivatedReason(reason);
        notificationChannelEntity.setUpdatedBy(actor.getId());;

        // Persist notification channel
        notificationChannelEntity = facilityRepo.save(notificationChannelEntity);

        // TODO: Cascade deactivation to related entities if needed

        // Audit Changes
        auditHelperService.auditUpdates(notificationChannelEntity, oldEntity, actor);

        // Build and Return notification channel Details
        return helper.buildNotificationChannelDetailsFromId(notificationChannelEntity.getFacilityId());
    }

    private HttpError performValidationforDeactivation(Long facilityId) {


        if (facilityId == null ) {
            return HttpError.conflict(ms.get(MNotificationChannel.NotificationChannel_code_required));
        }

        if(!facilityRepo.existsByFacilityIdAndIsActiveTrue(facilityId))
            return HttpError.conflict(ms.get(MNotificationChannel.deactivate_NotificationChannel_failed_details));


        return null;
    }

    @Transactional
    public FacilityDetails updateFacilityLogo(
            CurrentStaff actor,
            Long facilityId,
            MultipartFile logoFile
    ) throws IOException {

        FacilityEntity facility = facilityRepo.findById(facilityId)
                .orElseThrow(() -> HttpException.notFound(
                        "Facility not found",
                        "Invalid facility ID"
                ));

        // 1️⃣ Upload file (local / S3 / Azure / GCP)
        String logoUrl = fileStorageService.uploadFacilityLogo(
                facilityId,
                logoFile
        );

        // 2️⃣ Update entity
        facility.setLogoUrl(logoUrl);
        facility.setUpdatedBy(actor.getId());;

        facilityRepo.save(facility);

        return helper.buildFacilityDetailsFromEntity(facility);
    }



}



package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.AppObjUtils;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptListQueryCriteria;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptListItem;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListRes;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListRes.ApptDerivedStatusCount;
import sentia.aryamba.clinic_mgmt.modules.appointments.projs.ApptListItemProj;
import sentia.aryamba.clinic_mgmt.modules.commons.models.Actor;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.QueryApptListRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Handles appointment list queries with filtering, permission checks,
 * date normalization, and derived status resolution.
 */
@Service
@RequiredArgsConstructor
@Validated
public class QueryApptListService {

    private final QueryApptListRepo queryApptListRepo;
    private final ApptStatusResolver apptStatusResolver;
    private final StaffAccessService staffAccessService;

    /**
     * Returns a paged, filtered appointment list for the given actor.
     *
     * @param actor the authenticated actor (staff or patient)
     * @param req   filter and pagination parameters
     * @return paged appointment list with derived status counts
     */
    public QueryApptListRes queryApptList(
            @NotNull CurrentActor actor,
            @NotNull @Valid QueryApptListReq req
    ) {
        // Enforce role-based access and patient-scoping rules
        checkPermissions(actor, req);

        // Apply default pagination if not explicitly provided
        req.normalizePageParams();

        // Build canonical repo-facing criteria from the request contract
        ApptListQueryCriteria criteria = buildQueryCriteria(actor, req);

        // Resolve actor type flags for repo-layer query branching
        boolean isActorPatient = actor.getType().isPatient();
        boolean isActorDoctor = actor.getType().isStaff() && actor.asStaff().getRoleType().isDoctor();

        // Fetch paged appointment projections from the database
        PagedDbRes<ApptListItemProj> dbRes = queryApptListRepo.queryApptList(
                isActorPatient,
                isActorDoctor,
                actor.getFacilityId(),
                criteria
        );

        // Map projections to response items with derived statuses
        LocalDateTime now = LocalDateTime.now();
        List<ApptListItem> items = dbRes.getContent().stream()
                .map(proj -> mapToApptListItem(proj, now))
                .toList();

        // Fetch status counts for current filters, excluding the derived status filter
        ApptDerivedStatusCount statusCounts = queryApptListRepo.getStatusCounts(
                isActorPatient,
                isActorDoctor,
                actor.getFacilityId(),
                criteria
        );

        return new QueryApptListRes(
                items,
                dbRes.getTotalElements(),
                criteria.pageNumber(),
                criteria.pageSize(),
                statusCounts
        );
    }

    /**
     * Enforces role-based access. Staff requires ONLINE_APPOINTMENTS_VIEW permission.
     * Patients are restricted to their own appointments only.
     */
    private void checkPermissions(CurrentActor actor, QueryApptListReq req) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), Permissions.ONLINE_APPOINTMENTS_VIEW);
        } else if (actor.getType().isPatient()) {
            String patientActorId = actor.getActorId();

            if (!CollectionUtils.isEmpty(req.getPatientIds())) {
                // Reject if patientIds contains anything other than the actor's own ID
                if (req.getPatientIds().size() != 1 || !req.getPatientIds().get(0).equals(patientActorId)) {
                    throw new IllegalArgumentException("Patients can only view their own appointments");
                }
            }
        }
    }

    /**
     * Builds canonical repo-facing criteria from the public request contract.
     * <p>
     * Filter contract:
     * <ul>
     *   <li>{@code apptDateFromInclusive/apptDateToInclusive} — calendar-date bounds for appointment date.</li>
     *   <li>{@code apptDateTimeFromInclusive/apptDateTimeToExclusive} — datetime bounds for appointment overlap filtering.</li>
     *   <li>{@code createdDateFromInclusive/createdDateToInclusive} — calendar-date bounds, normalized to datetime.</li>
     *   <li>{@code createdDateTimeFromInclusive/createdDateTimeToExclusive} — datetime bounds, passed through unchanged.</li>
     * </ul>
     */
    private ApptListQueryCriteria buildQueryCriteria(CurrentActor actor, QueryApptListReq req) {
        validateMutuallyExclusiveDateModes(req);

        LocalDateTime createdDateTimeFromInclusive = req.getCreatedDateTimeFromInclusive();
        if (req.getCreatedDateFromInclusive() != null) {
            createdDateTimeFromInclusive = req.getCreatedDateFromInclusive().atStartOfDay();
        }
        LocalDateTime createdDateTimeToExclusive = req.getCreatedDateTimeToExclusive();
        if (req.getCreatedDateToInclusive() != null) {
            createdDateTimeToExclusive = req.getCreatedDateToInclusive().plusDays(1).atStartOfDay();
        }

        return new ApptListQueryCriteria(
                req.getDerivedStatuses(),
                req.getDerivedPaymentStatuses(),
                req.getQuery(),
                resolvePatientIds(actor, req),
                req.getDoctorIds(),
                req.getCreatedByIds(),
                req.getClinicalCategoryIds(),
                req.getApptTypeIds(),
                req.getMedicalRecordsStatuses(),
                req.getApptDateFromInclusive(),
                req.getApptDateToInclusive(),
                req.getApptDateTimeFromInclusive(),
                req.getApptDateTimeToExclusive(),
                createdDateTimeFromInclusive,
                createdDateTimeToExclusive,
                req.getSortCriteria(),
                req.getPageNumber(),
                req.getPageSize()
        );
    }

    /**
     * Rejects requests that mix calendar-date and datetime filters for the same dimension.
     */
    private void validateMutuallyExclusiveDateModes(QueryApptListReq req) {
        validateSingleDateMode(
                "appointment date filters",
                AppObjUtils.hasAny(req.getApptDateFromInclusive(), req.getApptDateToInclusive()),
                AppObjUtils.hasAny(req.getApptDateTimeFromInclusive(), req.getApptDateTimeToExclusive()),
                "apptDateFromInclusive/apptDateToInclusive",
                "apptDateTimeFromInclusive/apptDateTimeToExclusive"
        );

        validateSingleDateMode(
                "created date filters",
                AppObjUtils.hasAny(req.getCreatedDateFromInclusive(), req.getCreatedDateToInclusive()),
                AppObjUtils.hasAny(req.getCreatedDateTimeFromInclusive(), req.getCreatedDateTimeToExclusive()),
                "createdDateFromInclusive/createdDateToInclusive",
                "createdDateTimeFromInclusive/createdDateTimeToExclusive"
        );
    }

    private List<String> resolvePatientIds(CurrentActor actor, QueryApptListReq req) {
        if (actor.getType().isPatient()) {
            return List.of(actor.getActorId());
        }
        return req.getPatientIds();
    }

    /**
     * Throws 400 Bad Request if both date-only and datetime filters are set for the same dimension.
     */
    private void validateSingleDateMode(
            String label,
            boolean hasDateOnlyFilters,
            boolean hasDateTimeFilters,
            String dateOnlyFieldNames,
            String dateTimeFieldNames
    ) {
        if (hasDateOnlyFilters && hasDateTimeFilters) {
            throw HttpException.badRequest(
                    "Invalid appointment list filters",
                    label + " must use either " + dateOnlyFieldNames
                            + " or " + dateTimeFieldNames + ", not both."
            );
        }
    }

    /**
     * Maps a raw {@link ApptListItemProj} projection to an {@link ApptListItem} DTO
     * with resolved derived appointment and payment statuses.
     *
     * @param proj raw projection from the repository
     * @param now  current timestamp for derived status resolution
     * @return populated response DTO
     */
    private ApptListItem mapToApptListItem(ApptListItemProj proj, LocalDateTime now) {
        ApptListItem dto = new ApptListItem();

        // Appointment
        dto.setApptId(proj.getApptId());
        dto.setStatus(proj.getStatus());
        dto.setHoldExpiresAt(proj.getHoldExpiresAt());
        dto.setDerivedStatus(apptStatusResolver.resolveApptStatus(
                proj.getStatus(), proj.getHoldExpiresAt(), proj.getIsExpired()
        ));
        dto.setIsExpired(proj.getIsExpired());
        dto.setExpiredAt(proj.getExpiredAt());

        // Patient
        dto.setPatientId(proj.getPatientId());
        dto.setPatientName(proj.getPatientName());
        dto.setPatientSalutation(proj.getPatientSalutation());
        dto.setPatientProfilePictureUrl(proj.getPatientProfilePictureUrl());

        // Doctor
        dto.setDoctorId(proj.getDoctorId());
        dto.setDoctorSalutation(proj.getDoctorSalutation());
        dto.setDoctorFirstName(proj.getDoctorFirstName());
        dto.setDoctorLastName(proj.getDoctorLastName());
        dto.setDoctorProfilePictureUrl(proj.getDoctorProfilePictureUrl());
        dto.setDoctorSpeciality(proj.getDoctorSpeciality());

        // Slot
        dto.setSlotStartsAt(proj.getSlotStartsAt());
        dto.setSlotEndsAt(proj.getSlotEndsAt());

        // Payment
        dto.setPaymentStatus(proj.getPaymentStatus());
        dto.setIsFreeAppointment(proj.getIsFreeAppointment());
        dto.setDerivedPaymentStatus(apptStatusResolver.resolveApptPaymentStatus(
                proj.getHoldExpiresAt(),
                now,
                Boolean.TRUE.equals(proj.getIsFreeAppointment()),
                proj.getPaymentStatus(),
                proj.getRefundedAmount()
        ));

        // Medical Records
        dto.setHasMedicalRecordsToUpload(proj.getHasMedicalRecordsToUpload());
        dto.setIsMedicalRecordsUploaded(proj.getIsMedicalRecordsUploaded());

        // Clinical Category
        dto.setClinicalCategoryId(proj.getClinicalCategoryId());
        dto.setClinicalCategoryName(proj.getClinicalCategoryName());

        // Appointment Type
        dto.setApptTypeId(proj.getApptTypeId());
        dto.setApptTypeName(proj.getApptTypeName());

        // Cancellation Info
        if (ApptStatus.CANCELLED.equals(proj.getStatus())) {
            Actor cancelledByActor = null;
            if (proj.getCancelledById() != null || proj.getCancelledByUserType() != null || proj.getCancelledByName() != null) {
                cancelledByActor = new Actor(
                        proj.getCancelledById(),
                        proj.getCancelledByUserType(),
                        proj.getCancelledByName()
                );
            }
            dto.setCancellationInfo(new ApptListItem.CancellationInfo(
                    proj.getCancellationReasonCode(),
                    proj.getCancellationReason(),
                    proj.getCancelledAt(),
                    cancelledByActor,
                    Boolean.TRUE.equals(proj.getIsSystemInitiated())
            ));
        }

        // Audit
        dto.setCreatedAt(proj.getCreatedAt());

        return dto;
    }
}

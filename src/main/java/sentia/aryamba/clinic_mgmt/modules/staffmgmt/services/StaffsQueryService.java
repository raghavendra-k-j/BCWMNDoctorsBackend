package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;
import sentia.aryamba.clinic_mgmt.modules.commons.models.SortDirection;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.AdminContactDTO;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.QueryStaffsReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListItem;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListQueryCriteria;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.List;
import java.util.Objects;

/**
 * Handles staff list querying, staff details lookup,
 * and admin contact retrieval for staff management flows.
 */
@Service
@RequiredArgsConstructor
@Validated
public class StaffsQueryService {

    private final StaffRepo staffRepo;
    private final StaffDetailsHelper staffDetailsHelper;
    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;
    private final RoleRepo roleRepo;

    /**
     * Returns a paged staff list for the current actor after
     * normalizing the request and building canonical query criteria.
     */
    public PagedRes<StaffListItem> queryStaffs(@NotNull CurrentActor actor, QueryStaffsReq req) {
        checkQueryAccess(actor);
        QueryStaffsReq normalizedReq = normalizeQueryRequest(req);
        StaffListQueryCriteria criteria = buildQueryCriteria(normalizedReq);
        PagedDbRes<StaffListItem> dbRes = staffRepo.queryStaffs(actor.getFacilityId(), criteria);
        return buildPagedResponse(dbRes, criteria);
    }

    /**
     * Preserves the current endpoint access behavior without
     * re-enabling the deferred STAFF_VIEW permission enforcement.
     */
    private void checkQueryAccess(CurrentActor actor) {
        //TODO: Implement permissions
    }

    /**
     * Creates a safe request instance and applies
     * pagination and string normalization before repo delegation.
     */
    private QueryStaffsReq normalizeQueryRequest(QueryStaffsReq req) {
        QueryStaffsReq normalizedReq = req != null ? req : new QueryStaffsReq();
        normalizedReq.normalizePageParams();
        StringTrimmer.trimAllStringsToNull(normalizedReq);
        return normalizedReq;
    }

    /**
     * Builds canonical repo-facing criteria from the normalized request.
     * Sorting is normalized here so the repository receives clean inputs only.
     */
    private StaffListQueryCriteria buildQueryCriteria(QueryStaffsReq req) {
        return new StaffListQueryCriteria(
                req.getSearchQuery(),
                req.getIsActive(),
                req.getRoleIds(),
                normalizeSortCriteria(req.getSortCriteria()),
                req.getPageNumber(),
                req.getPageSize()
        );
    }

    /**
     * Trims and validates sort criteria entries while
     * defaulting missing directions to ascending order.
     */
    private List<SortCriteria> normalizeSortCriteria(List<SortCriteria> sortCriteria) {
        if (sortCriteria == null || sortCriteria.isEmpty()) {
            return null;
        }

        List<SortCriteria> normalized = sortCriteria.stream()
                .filter(Objects::nonNull)
                .map(item -> new SortCriteria(
                        StringUtils.trimToNull(item.getField()),
                        item.getDirection() != null ? item.getDirection() : SortDirection.ASC
                ))
                .filter(item -> item.getField() != null)
                .toList();

        return normalized.isEmpty() ? null : normalized;
    }

    /**
     * Converts the repository result into the public paged response.
     * Pagination metadata is copied from canonical query criteria.
     */
    private PagedRes<StaffListItem> buildPagedResponse(
            PagedDbRes<StaffListItem> dbRes,
            StaffListQueryCriteria criteria
    ) {
        PagedRes<StaffListItem> res = new PagedRes<>();
        res.setContent(dbRes.getContent());
        res.setTotalElements(dbRes.getTotalElements());
        res.setPageNumber(criteria.pageNumber());
        res.setPageSize(criteria.pageSize());
        return res;
    }

    /**
     * Returns staff details after enforcing self-or-view access checks.
     * This method keeps existing staff detail behavior unchanged.
     */
    public StaffDetails getStaffDetailsById(@NotNull CurrentStaff actor, @NotNull Long staffId) {
        if (!actor.getId().equals(staffId)) {
            staffAccessService.checkPermission(actor, Permissions.STAFF_VIEW);
        }

        StaffEntity staffEntity = staffRepo.findByFacilityIdAndStaffId(actor.getFacilityId(), staffId).orElse(null);
        if (staffEntity == null) {
            HttpError error = HttpError.notFound(ms.get(MStaffMgmt.staff_not_found_title, ms.get(MStaffMgmt.staff_not_found_details)));
            throw HttpException.fromError(error);
        }

        return staffDetailsHelper.buildStaffDetailsFromEntity(staffEntity);
    }

    /**
     * Returns the active admin contact details for the configured admin role.
     * A missing admin role or staff record is treated as an error condition.
     */
    public AdminContactDTO getAdminContact() {
        RoleEntity role = roleRepo.findByName("Admin")
                .orElseThrow(() -> new RuntimeException("Admin role not found"));

        StaffEntity admin = staffRepo
                .findTopByRoleIdAndIsActiveTrue(role.getRoleId())
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        return new AdminContactDTO(
                admin.getEmail(),
                admin.getPhone(),
                admin.getPasswordHash()
        );
    }
}

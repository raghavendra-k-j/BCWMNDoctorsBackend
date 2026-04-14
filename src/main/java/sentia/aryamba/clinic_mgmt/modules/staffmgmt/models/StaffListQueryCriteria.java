package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import sentia.aryamba.clinic_mgmt.modules.commons.models.SortCriteria;

import java.util.List;

/**
 * Canonical repo-facing criteria for staff list queries.
 * This keeps repository filtering separate from controller DTO concerns.
 */
public record StaffListQueryCriteria(
        String searchQuery,
        Boolean isActive,
        List<Long> roleIds,
        List<SortCriteria> sortCriteria,
        int pageNumber,
        int pageSize
) {}

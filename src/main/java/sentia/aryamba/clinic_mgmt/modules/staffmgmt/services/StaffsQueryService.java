package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.QueryStaffsReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListItem;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.specs.QueryStaffSpecs;

@Service
@RequiredArgsConstructor
public class StaffsQueryService {

    private final StaffRepo staffRepo;

    public PagedRes<StaffListItem> queryStaffs(CurrentStaff staff, QueryStaffsReq req) {
        if (staff == null) throw HttpException.unauthorized();
        if (req == null) throw HttpException.requestBodyRequired();

        req.normalizePageParams();

        // Create the spec object for the repository layer
        QueryStaffSpecs specs = new QueryStaffSpecs();

        // Map from the request (req)
        specs.setPageNumber(req.getPageNumber());
        specs.setPageSize(req.getPageSize());
        specs.setSearchQuery(StringUtils.trimToNull(req.getSearchQuery()));
        specs.setIsActive(req.getIsActive());
        specs.setRoleIds(req.getRoleIds());

        // Map context from the authenticated staff
        specs.setFacilityId(staff.getFacilityId());
        specs.setBranchId(staff.getBranchId());

        // Call the repository
        PagedDbRes<StaffListItem> dbRes = staffRepo.queryStaffs(specs);

        // Convert to PagedRes
        PagedRes<StaffListItem> res = new PagedRes<>();
        res.setContent(dbRes.getContent());
        res.setTotalElements(dbRes.getTotalElements());
        res.setPageNumber(req.getPageNumber());
        res.setPageSize(req.getPageSize());
        return res;
    }
}
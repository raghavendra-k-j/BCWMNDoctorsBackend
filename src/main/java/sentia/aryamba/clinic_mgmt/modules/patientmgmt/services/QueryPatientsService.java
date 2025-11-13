package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientListItem;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.QueryPatientsReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.specs.QueryPatientsSpecs;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

@Service
@RequiredArgsConstructor
public class QueryPatientsService {

    private final PatientRepo patientRepo;
    private final StaffAccessService staffAccessService;

    public PagedRes<PatientListItem> queryPatients(CurrentStaff staff, QueryPatientsReq req) {
        staffAccessService.ensureAuthorized(staff);
        if (req == null) {
            req = new QueryPatientsReq();
        }

        req.normalizePageParams();

        QueryPatientsSpecs specs = new QueryPatientsSpecs();
        specs.setPageNumber(req.getPageNumber());
        specs.setPageSize(req.getPageSize());
        specs.setSearchQuery(StringUtils.trimToNull(req.getSearchQuery()));
        specs.setIsActive(req.getIsActive());
        specs.setFacilityId(staff.getFacilityId());
        specs.setBranchId(staff.getBranchId());

        PagedDbRes<PatientListItem> dbRes = patientRepo.queryPatients(specs);

        PagedRes<PatientListItem> res = new PagedRes<>();
        res.setContent(dbRes.getContent());
        res.setTotalElements(dbRes.getTotalElements());
        res.setPageNumber(req.getPageNumber());
        res.setPageSize(req.getPageSize());

        return res;
    }
}
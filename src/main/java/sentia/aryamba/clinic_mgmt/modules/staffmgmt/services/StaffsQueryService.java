package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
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
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

@Service
@RequiredArgsConstructor
@Validated
public class StaffsQueryService {

    private final StaffRepo staffRepo;
    private final StaffDetailsHelper staffDetailsHelper;
    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;
    private final RoleRepo roleRepo;

    //#region Query Staffs
    public PagedRes<StaffListItem> queryStaffs(@NotNull CurrentActor actor, QueryStaffsReq req) {
        // Check Permissions
        //TODO: (RKJ) Add access later - removed to allow  accesss for searching patient
//        staffAccessService.checkPermission(actor, Permissions.STAFF_VIEW);

        // Normalize Request
        if (req == null) req = new QueryStaffsReq();
        req.normalizePageParams();
        StringTrimmer.trimAllStringsToNull(req);

        // Add Scope
        req.setFacilityId(actor.getFacilityId());

        // Call the repository
        PagedDbRes<StaffListItem> dbRes = staffRepo.queryStaffs(req);

        // Convert to PagedRes
        PagedRes<StaffListItem> res = new PagedRes<>();
        res.setContent(dbRes.getContent());
        res.setTotalElements(dbRes.getTotalElements());
        res.setPageNumber(req.getPageNumber());
        res.setPageSize(req.getPageSize());
        return res;
    }
    //#endregion

    //#region Staff Details
    public StaffDetails getStaffDetailsById(@NotNull CurrentStaff actor, @NotNull Long staffId) {
        // Check Permissions If Not Self
        if (!actor.getId().equals(staffId)) {
            staffAccessService.checkPermission(actor, Permissions.STAFF_VIEW);
        }

        // Fetch Staff Entity
        StaffEntity staffEntity = staffRepo.findByFacilityIdAndStaffId(actor.getFacilityId(), staffId).orElse(null);
        if (staffEntity == null) {
            HttpError error = HttpError.notFound(ms.get(MStaffMgmt.staff_not_found_title, ms.get(MStaffMgmt.staff_not_found_details)));
            throw HttpException.fromError(error);
        }

        // Build Staff Details
        return staffDetailsHelper.buildStaffDetailsFromEntity(staffEntity);
    }
    //#endregion

    public AdminContactDTO getAdminContact() {

        RoleEntity role = roleRepo.findByName("Admin").get();
        if(role != null) {
            StaffEntity admin = staffRepo
                    .findTopByRoleIdAndIsActiveTrue(role.getRoleId())
                    .orElseThrow(() -> new RuntimeException("Admin not found"));


            return new AdminContactDTO(
                    admin.getEmail(),
                    admin.getPhone(),
                    admin.getPasswordHash()
            );
        }else
            return null;
    }

}
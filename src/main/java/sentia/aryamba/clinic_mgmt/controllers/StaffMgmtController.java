package sentia.aryamba.clinic_mgmt.controllers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.UpdateActivatableReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.StaffActiveStatusService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.QueryStaffsReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListItem;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffDetailsService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffMediaService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffUpsertService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffsQueryService;

import java.util.Map;

@RestController
@RequestMapping("/staff")
@RequiredArgsConstructor
public class StaffMgmtController {

    private final CurrentStaffService currentStaffService;
    private final StaffsQueryService staffsQueryService;
    private final StaffDetailsService staffDetailsService;
    private final StaffUpsertService staffUpsertService;
    private final StaffMediaService staffMediaService;
    private final StaffActiveStatusService staffActiveStatusService;

    @PostMapping("/query")
    public ResponseEntity<PagedRes<StaffListItem>> query(HttpServletRequest request, @RequestBody QueryStaffsReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        PagedRes<StaffListItem> res = staffsQueryService.queryStaffs(actor, req);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{staffId}")
    public ResponseEntity<StaffDetails> getStaffDetail(HttpServletRequest request, @PathVariable Long staffId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        StaffDetails staffDetail = staffDetailsService.getStaffDetailsById(actor, staffId);
        return ResponseEntity.ok(staffDetail);
    }

    @PostMapping
    public ResponseEntity<StaffDetails> createStaff(HttpServletRequest request, @RequestBody StaffUpsertReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        StaffDetails createdStaff = staffUpsertService.createStaff(actor, req);
        return ResponseEntity.ok(createdStaff);
    }

    @PostMapping("/{staffId}/update")
    public ResponseEntity<StaffDetails> updateStaff(HttpServletRequest request, @PathVariable Long staffId, @RequestBody StaffUpsertReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        req.setId(staffId);
        StaffDetails updatedStaff = staffUpsertService.updateStaff(actor, req);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/update-profile-picture")
    public ResponseEntity<StaffDetails> updateProfilePicture(HttpServletRequest request, @PathVariable Long staffId, @RequestParam(value = "file", required = false) MultipartFile file) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        StaffDetails updatedStaff = staffMediaService.updateProfilePicture(actor, staffId, file);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/deactivate")
    public ResponseEntity<StaffDetails> deactivateStaff(
            HttpServletRequest request,
            @PathVariable("staffId") Long staffId,
            @RequestBody Map<String, String> body
    ) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        String reason = body.get("reason");
        StaffDetails updatedStaff = staffActiveStatusService.deactivateStaff(actor, staffId, reason);
        return ResponseEntity.ok(updatedStaff);
    }

}

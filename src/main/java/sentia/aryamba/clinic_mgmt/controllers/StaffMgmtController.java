package sentia.aryamba.clinic_mgmt.controllers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.UpdateActivatableReq;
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

@RestController
@RequestMapping("/staff")
@RequiredArgsConstructor
public class StaffMgmtController {

    private final CurrentStaffService currentStaffService;
    private final StaffsQueryService staffsQueryService;
    private final StaffDetailsService staffDetailsService;
    private final StaffUpsertService staffUpsertService;
    private final StaffMediaService staffMediaService;

    @PostMapping("/query")
    public ResponseEntity<PagedRes<StaffListItem>> query(
            HttpServletRequest request,
            @RequestBody QueryStaffsReq req
    ) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        PagedRes<StaffListItem> res = staffsQueryService.queryStaffs(staff, req);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{staffId}")
    public ResponseEntity<StaffDetails> getStaffDetail(
            HttpServletRequest request,
            @PathVariable Long staffId
    ) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        StaffDetails staffDetail = staffDetailsService.getStaffDetailsById(staff, staffId);
        return ResponseEntity.ok(staffDetail);
    }

    @PostMapping
    public ResponseEntity<StaffDetails> createStaff(
            HttpServletRequest request,
            @RequestBody StaffUpsertReq req
    ) {
        CurrentStaff currentStaff = currentStaffService.requireFromRequest(request);
        StaffDetails createdStaff = staffUpsertService.createStaff(currentStaff, req);
        return ResponseEntity.ok(createdStaff);
    }

    @PostMapping("/{staffId}/update")
    public ResponseEntity<StaffDetails> updateStaff(
            HttpServletRequest request,
            @PathVariable Long staffId,
            @RequestBody StaffUpsertReq req
    ) {
        CurrentStaff currentStaff = currentStaffService.requireFromRequest(request);
        req.setId(staffId);
        StaffDetails updatedStaff = staffUpsertService.updateStaff(currentStaff, req);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/update-profile-picture")
    public ResponseEntity<StaffDetails> updateProfilePicture(
            HttpServletRequest request,
            @PathVariable Long staffId,
            @RequestParam("file") MultipartFile file
    ) {
        CurrentStaff currentStaff = currentStaffService.requireFromRequest(request);
        StaffDetails updatedStaff = staffMediaService.updateProfilePicture(currentStaff, staffId, file);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/update-registration-certificate")
    public ResponseEntity<StaffDetails> updateRegistrationCertificate(
            HttpServletRequest request,
            @PathVariable Long staffId,
            @RequestParam("file") MultipartFile file
    ) {
        CurrentStaff currentStaff = currentStaffService.requireFromRequest(request);
        StaffDetails updatedStaff = staffMediaService.updateRegistrationCertificate(currentStaff, staffId, file);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/update-digital-signature")
    public ResponseEntity<StaffDetails> updateDigitalSignature(
            HttpServletRequest request,
            @PathVariable Long staffId,
            @RequestParam("file") MultipartFile file
    ) {
        CurrentStaff currentStaff = currentStaffService.requireFromRequest(request);
        StaffDetails updatedStaff = staffMediaService.updateDigitalSignature(currentStaff, staffId, file);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/update-status")
    public ResponseEntity<StaffDetails> updateStatus(
            HttpServletRequest request,
            @PathVariable Long staffId,
            @RequestBody UpdateActivatableReq req
    ) {
        CurrentStaff currentStaff = currentStaffService.requireFromRequest(request);
        req.setId(staffId);
        StaffDetails updatedStaff = staffUpsertService.updateActiveStatus(currentStaff, req);
        return ResponseEntity.ok(updatedStaff);
    }
}

package sentia.aryamba.clinic_mgmt.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.StaffActiveStatusService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.*;

import java.util.List;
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
    private final DoctorFeeService doctorFeeService;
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
    public ResponseEntity<StaffDetails> deactivateStaff(HttpServletRequest request, @PathVariable("staffId") Long staffId, @RequestBody Map<String, String> body) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        String reason = body.get("reason");
        StaffDetails updatedStaff = staffActiveStatusService.deactivateStaff(actor, staffId, reason);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/fees")
    public ResponseEntity<DoctorFeeDetails> addDoctorFeeForDoctor(HttpServletRequest request, @PathVariable Long staffId, @RequestBody @Valid CreateDoctorFeeReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        DoctorFeeDetails createdFee = doctorFeeService.createDoctorFee(actor, staffId, req);
        return ResponseEntity.ok(createdFee);
    }

    // GET active fees for doctor
    @GetMapping("/{staffId}/fees")
    public ResponseEntity<List<DoctorFeeListItem>> listDoctorFees(HttpServletRequest request, @PathVariable Long staffId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<DoctorFeeListItem> list = doctorFeeService.listActiveFees(actor, staffId);
        return ResponseEntity.ok(list);
    }

    // Add Doctor Fee using body (admin supplies doctorId)
    @PostMapping("/fees")
    public ResponseEntity<DoctorFeeDetails> addDoctorFee(HttpServletRequest request, @RequestBody @Valid CreateDoctorFeeReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        DoctorFeeDetails createdFee = doctorFeeService.createDoctorFee(actor, null, req);
        return ResponseEntity.ok(createdFee);
    }

    // Deactivate a doctor fee
    @PostMapping("/fees/{feeId}/deactivate")
    public ResponseEntity<DoctorFeeDetails> deactivateDoctorFee(HttpServletRequest request, @PathVariable Long feeId, @RequestBody Map<String, String> body) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        String reason = body.get("reason");
        DoctorFeeDetails res = doctorFeeService.deactivateDoctorFee(actor, feeId, reason);
        return ResponseEntity.ok(res);
    }

    // Create default fees for all doctors (testing purpose)
    @PostMapping("/fees/create-default-for-all")
    public ResponseEntity<List<DoctorFeeDetails>> createDefaultFeesForAll(HttpServletRequest request) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<DoctorFeeDetails> res = doctorFeeService.createDefaultFeesForAllDoctors(actor);
        return ResponseEntity.ok(res);
    }

}

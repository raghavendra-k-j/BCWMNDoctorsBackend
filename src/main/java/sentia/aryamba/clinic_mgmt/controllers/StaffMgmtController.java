package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.DoctorSlotListItem;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.GenerateSlotsReq;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.SlotInfo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.services.GenerateSlotsService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/staff")
@RequiredArgsConstructor
@Tag(name = "Staff Management", description = "Operations related to staff management")
public class StaffMgmtController {

    private final CurrentStaffService currentStaffService;
    private final StaffsQueryService staffsQueryService;
    private final StaffUpsertService staffUpsertService;
    private final StaffMediaService staffMediaService;
    private final GenerateSlotsService generateSlotsService;
    private final StaffPasswordService staffPasswordService;
    private final DoctorFeeService doctorFeeService;
    private final StaffDeactivateService staffDeactivateService;

    //#region Staff Queries & Details

    @PostMapping("/query")
    @Operation(summary = "Query Staffs")
    public ResponseEntity<PagedRes<StaffListItem>> query(HttpServletRequest request, @RequestBody QueryStaffsReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        PagedRes<StaffListItem> res = staffsQueryService.queryStaffs(actor, req);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{staffId}")
    @Operation(summary = "Get Staff Details")
    public ResponseEntity<StaffDetails> getStaffDetail(HttpServletRequest request, @PathVariable Long staffId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        StaffDetails staffDetail = staffsQueryService.getStaffDetailsById(actor, staffId);
        return ResponseEntity.ok(staffDetail);
    }

    //#endregion


    //#region Staff Upsert & Media

    @PostMapping
    @Operation(summary = "Create Staff")
    public ResponseEntity<StaffDetails> createStaff(HttpServletRequest request, @Valid @RequestBody StaffUpsertReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        StaffDetails createdStaff = staffUpsertService.createStaff(actor, req);
        return ResponseEntity.ok(createdStaff);
    }

    @PostMapping("/{staffId}/update")
    @Operation(summary = "Update Staff")
    public ResponseEntity<StaffDetails> updateStaff(HttpServletRequest request, @PathVariable Long staffId, @Valid @RequestBody StaffUpsertReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        req.setStaffId(staffId);
        StaffDetails updatedStaff = staffUpsertService.updateStaff(actor, req);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/update-profile-picture")
    @Operation(summary = "Update Profile Picture")
    public ResponseEntity<StaffDetails> updateProfilePicture(HttpServletRequest request, @PathVariable Long staffId, @RequestParam(value = "file", required = false) MultipartFile file) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        StaffDetails updatedStaff = staffMediaService.updateProfilePicture(actor, staffId, file);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/update-registration-certificate")
    @Operation(summary = "Update Registration Certificate")
    public ResponseEntity<StaffDetails> updateRegistrationCertificate(HttpServletRequest request, @PathVariable Long staffId, @RequestParam(value = "file", required = false) MultipartFile file) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        StaffDetails updatedStaff = staffMediaService.updateRegistrationCertificate(actor, staffId, file);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/update-digital-signature")
    @Operation(summary = "Update Digital Signature")
    public ResponseEntity<StaffDetails> updateDigitalSignature(HttpServletRequest request, @PathVariable Long staffId, @RequestParam(value = "file", required = false) MultipartFile file) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        StaffDetails updatedStaff = staffMediaService.updateDigitalSignature(actor, staffId, file);
        return ResponseEntity.ok(updatedStaff);
    }

    //#endregion


    //#region Staff Lifecycle & Security

    @PostMapping("/{staffId}/deactivate")
    @Operation(summary = "Deactivate Staff")
    public ResponseEntity<StaffDetails> deactivateStaff(HttpServletRequest request, @PathVariable("staffId") Long staffId, @Valid @RequestBody DeactivateEntityReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        StaffDetails updatedStaff = staffDeactivateService.deactivateStaff(actor, staffId, req);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/change-password")
    @Operation(summary = "Change Staff Password")
    public ResponseEntity<StaffDetails> changeStaffPassword(HttpServletRequest request, @PathVariable Long staffId, @RequestBody @Valid ChangeStaffPasswordReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        StaffDetails updated = staffPasswordService.changeStaffPassword(actor, staffId, req);
        return ResponseEntity.ok(updated);
    }

    //#endregion


    //#region Doctor Slots Management

    @PostMapping("/{staffId}/generate-slots")
    @Operation(summary = "Generate Doctor Slots")
    public ResponseEntity<DoctorSlotListItem> generateSlots(HttpServletRequest request, @PathVariable Long staffId, @RequestBody @Valid GenerateSlotsReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        req.setDoctorId(staffId);
        DoctorSlotListItem res = generateSlotsService.generateSlots(actor, req);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{staffId}/slots")
    @Operation(summary = "List Doctor Slots")
    public ResponseEntity<List<SlotInfo>> listDoctorSlots(HttpServletRequest request, @PathVariable Long staffId, @RequestParam(value = "startDate", required = false) String startDateStr, @RequestParam(value = "endDate", required = false) String endDateStr) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);

        LocalDate startDate = (startDateStr != null && !startDateStr.isBlank()) ? LocalDate.parse(startDateStr) : null;
        LocalDate endDate = (endDateStr != null && !endDateStr.isBlank()) ? LocalDate.parse(endDateStr) : null;

        List<SlotInfo> slots = generateSlotsService.listDoctorSlots(actor, staffId, startDate, endDate);
        return ResponseEntity.ok(slots);
    }

    //#endregion


    //#region Doctor Fee Management

    @PostMapping("/{staffId}/fees")
    @Operation(summary = "Add Doctor Fee")
    public ResponseEntity<DoctorFeeDetails> addDoctorFeeForDoctor(HttpServletRequest request, @PathVariable Long staffId, @RequestBody @Valid CreateDoctorFeeReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        DoctorFeeDetails createdFee = doctorFeeService.createDoctorFee(actor, staffId, req);
        return ResponseEntity.ok(createdFee);
    }

    @GetMapping("/{staffId}/fees")
    @Operation(summary = "List Doctor Fees")
    public ResponseEntity<List<DoctorFeeListItem>> listDoctorFees(HttpServletRequest request, @PathVariable Long staffId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<DoctorFeeListItem> list = doctorFeeService.listActiveFees(actor, staffId);
        return ResponseEntity.ok(list);
    }

    @PostMapping("/fees")
    @Operation(summary = "Add Doctor Fee (Admin)")
    public ResponseEntity<DoctorFeeDetails> addDoctorFee(HttpServletRequest request, @RequestBody @Valid CreateDoctorFeeReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        DoctorFeeDetails createdFee = doctorFeeService.createDoctorFee(actor, null, req);
        return ResponseEntity.ok(createdFee);
    }

    @PostMapping("/fees/{feeId}/deactivate")
    @Operation(summary = "Deactivate Doctor Fee")
    public ResponseEntity<DoctorFeeDetails> deactivateDoctorFee(HttpServletRequest request, @PathVariable Long feeId, @RequestBody Map<String, String> body) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        String reason = body.get("reason");
        DoctorFeeDetails res = doctorFeeService.deactivateDoctorFee(actor, feeId, reason);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/fees/create-default-for-all")
    @Operation(summary = "Create Default Fees For All Doctors")
    public ResponseEntity<List<DoctorFeeDetails>> createDefaultFeesForAll(HttpServletRequest request) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<DoctorFeeDetails> res = doctorFeeService.createDefaultFeesForAllDoctors(actor);
        return ResponseEntity.ok(res);
    }

    //#endregion
}

package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.SlotInfo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActiveStatusService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.ChangeStaffPasswordReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffPasswordService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.services.GenerateSlotsService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.GenerateSlotsReq;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.DoctorSlotListItem;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/staff")
@RequiredArgsConstructor
@Tag(name = "Staff Management", description = "Operations related to staff management")
public class StaffMgmtController {

    private final CurrentStaffService currentStaffService;
    private final StaffsQueryService staffsQueryService;
    private final StaffDetailsService staffDetailsService;
    private final StaffUpsertService staffUpsertService;
    private final StaffMediaService staffMediaService;
    private final GenerateSlotsService generateSlotsService;
    private final StaffPasswordService staffPasswordService;
    private final DoctorFeeService doctorFeeService;
    private final StaffActiveStatusService staffActiveStatusService;

    @PostMapping("/query")
    @Operation(summary = "Query Staffs", description = "Query staff records with filtering and pagination")
    public ResponseEntity<PagedRes<StaffListItem>> query(HttpServletRequest request, @RequestBody QueryStaffsReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        PagedRes<StaffListItem> res = staffsQueryService.queryStaffs(actor, req);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{staffId}")
    @Operation(summary = "Get Staff Details", description = "Retrieve detailed information of a staff by ID")
    public ResponseEntity<StaffDetails> getStaffDetail(HttpServletRequest request, @PathVariable Long staffId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        StaffDetails staffDetail = staffDetailsService.getStaffDetailsById(actor, staffId);
        return ResponseEntity.ok(staffDetail);
    }

    @PostMapping
    @Operation(summary = "Create Staff", description = "Create a new staff record")
    public ResponseEntity<StaffDetails> createStaff(HttpServletRequest request, @RequestBody StaffUpsertReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        StaffDetails createdStaff = staffUpsertService.createStaff(actor, req);
        return ResponseEntity.ok(createdStaff);
    }

    @PostMapping("/{staffId}/update")
    @Operation(summary = "Update Staff", description = "Update an existing staff record by staff ID")
    public ResponseEntity<StaffDetails> updateStaff(HttpServletRequest request, @PathVariable Long staffId, @RequestBody StaffUpsertReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        req.setId(staffId);
        StaffDetails updatedStaff = staffUpsertService.updateStaff(actor, req);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/update-profile-picture")
    @Operation(summary = "Update Profile Picture", description = "Update a staff member's profile picture")
    public ResponseEntity<StaffDetails> updateProfilePicture(HttpServletRequest request, @PathVariable Long staffId, @RequestParam(value = "file", required = false) MultipartFile file) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        StaffDetails updatedStaff = staffMediaService.updateProfilePicture(actor, staffId, file);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/deactivate")
    @Operation(summary = "Deactivate Staff", description = "Deactivate a staff member with an optional reason")
    public ResponseEntity<StaffDetails> deactivateStaff(HttpServletRequest request, @PathVariable("staffId") Long staffId, @RequestBody Map<String, String> body) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        String reason = body.get("reason");
        StaffDetails updatedStaff = staffActiveStatusService.deactivateStaff(actor, staffId, reason);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/change-password")
    @Operation(summary = "Change Staff Password", description = "Change password for a staff member. For self, provide currentPassword and newPassword; admins can reset without currentPassword.")
    public ResponseEntity<StaffDetails> changeStaffPassword(HttpServletRequest request, @PathVariable Long staffId, @RequestBody @Valid ChangeStaffPasswordReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        StaffDetails updated = staffPasswordService.changeStaffPassword(actor, staffId, req);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{staffId}/generate-slots")
    @Operation(summary = "Generate Doctor Slots", description = "Generate default slots for a doctor on a specific date (hardcoded timings).")
    public ResponseEntity<DoctorSlotListItem> generateSlots(HttpServletRequest request, @PathVariable Long staffId, @RequestBody @Valid GenerateSlotsReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        // Ensure doctorId matches path param
        req.setDoctorId(staffId);
        DoctorSlotListItem res = generateSlotsService.generateSlots(actor, req);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{staffId}/slots")
    @Operation(summary = "List Doctor Slots", description = "List slots for a doctor. Optional query params: startDate and endDate in YYYY-MM-DD format. Defaults to today if not supplied.")
    public ResponseEntity<List<SlotInfo>> listDoctorSlots(HttpServletRequest request,
                                                                                                           @PathVariable Long staffId,
                                                                                                           @RequestParam(value = "startDate", required = false) String startDateStr,
                                                                                                           @RequestParam(value = "endDate", required = false) String endDateStr) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);

        java.time.LocalDate startDate = (startDateStr != null && !startDateStr.isBlank()) ? java.time.LocalDate.parse(startDateStr) : null;
        java.time.LocalDate endDate = (endDateStr != null && !endDateStr.isBlank()) ? java.time.LocalDate.parse(endDateStr) : null;

        List<SlotInfo> slots = generateSlotsService.listDoctorSlots(actor, staffId, startDate, endDate);
        return ResponseEntity.ok(slots);
    }

    @PostMapping("/{staffId}/fees")
    @Operation(summary = "Add Doctor Fee", description = "Add a doctor fee for a specific doctor by staff ID")
    public ResponseEntity<DoctorFeeDetails> addDoctorFeeForDoctor(HttpServletRequest request, @PathVariable Long staffId, @RequestBody @Valid CreateDoctorFeeReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        DoctorFeeDetails createdFee = doctorFeeService.createDoctorFee(actor, staffId, req);
        return ResponseEntity.ok(createdFee);
    }

    @GetMapping("/{staffId}/fees")
    @Operation(summary = "List Doctor Fees", description = "List active fees for a specific doctor by staff ID")
    public ResponseEntity<List<DoctorFeeListItem>> listDoctorFees(HttpServletRequest request, @PathVariable Long staffId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<DoctorFeeListItem> list = doctorFeeService.listActiveFees(actor, staffId);
        return ResponseEntity.ok(list);
    }

    @PostMapping("/fees")
    @Operation(summary = "Add Doctor Fee (Admin)", description = "Add a doctor fee with doctor ID supplied in the request body (Admin only)")
    public ResponseEntity<DoctorFeeDetails> addDoctorFee(HttpServletRequest request, @RequestBody @Valid CreateDoctorFeeReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        DoctorFeeDetails createdFee = doctorFeeService.createDoctorFee(actor, null, req);
        return ResponseEntity.ok(createdFee);
    }

    @PostMapping("/fees/{feeId}/deactivate")
    @Operation(summary = "Deactivate Doctor Fee", description = "Deactivate a doctor fee with a reason")
    public ResponseEntity<DoctorFeeDetails> deactivateDoctorFee(HttpServletRequest request, @PathVariable Long feeId, @RequestBody Map<String, String> body) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        String reason = body.get("reason");
        DoctorFeeDetails res = doctorFeeService.deactivateDoctorFee(actor, feeId, reason);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/fees/create-default-for-all")
    @Operation(summary = "Create Default Fees For All Doctors", description = "Create default doctor fees for all doctors (for testing purposes)")
    public ResponseEntity<List<DoctorFeeDetails>> createDefaultFeesForAll(HttpServletRequest request) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<DoctorFeeDetails> res = doctorFeeService.createDefaultFeesForAllDoctors(actor);
        return ResponseEntity.ok(res);
    }
}

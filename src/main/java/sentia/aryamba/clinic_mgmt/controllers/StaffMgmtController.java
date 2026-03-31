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
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.ChangePasswordReq;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.services.PasswordChangeService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffPolicyService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffUpsertPolicy;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/staff")
@RequiredArgsConstructor
@Tag(name = "Staff Management", description = "Operations related to staff management")
public class StaffMgmtController {

    private final CurrentActorService currentActorService;
    private final StaffsQueryService staffsQueryService;
    private final StaffUpsertService staffUpsertService;
    private final StaffMediaService staffMediaService;
    private final PasswordChangeService passwordChangeService;
    private final DoctorFeeService doctorFeeService;
    private final StaffDeactivateService staffDeactivateService;
    private final StaffPolicyService staffPolicyService;

    //#region Staff Queries & Details

    @PostMapping("/query")
    @Operation(summary = "Query Staffs")
    public ResponseEntity<PagedRes<StaffListItem>> query(HttpServletRequest request, @RequestBody QueryStaffsReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        PagedRes<StaffListItem> res = staffsQueryService.queryStaffs(actor, req);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{staffId}")
    @Operation(summary = "Get Staff Details")
    public ResponseEntity<StaffDetails> getStaffDetail(HttpServletRequest request, @PathVariable Long staffId) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        StaffDetails staffDetail = staffsQueryService.getStaffDetailsById(actor, staffId);
        return ResponseEntity.ok(staffDetail);
    }

    //#endregion


    //#region Staff Upsert & Media

    @PostMapping
    @Operation(summary = "Create Staff")
    public ResponseEntity<StaffDetails> createStaff(HttpServletRequest request, @Valid @RequestBody StaffUpsertReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        StaffDetails createdStaff = staffUpsertService.createStaff(actor, req);
        return ResponseEntity.ok(createdStaff);
    }

    @GetMapping("/upsert-policy")
    @Operation(summary = "Get staff upsert policy")
    public ResponseEntity<StaffUpsertPolicy> getUpsertPolicy() {
        StaffUpsertPolicy policy = staffPolicyService.getStaffUpsertPolicy();
        return ResponseEntity.ok(policy);
    }

    @PostMapping("/{staffId}/update")
    @Operation(summary = "Update Staff")
    public ResponseEntity<StaffDetails> updateStaff(HttpServletRequest request, @PathVariable Long staffId, @Valid @RequestBody StaffUpsertReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        req.setStaffId(staffId);
        StaffDetails updatedStaff = staffUpsertService.updateStaff(actor, req);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/update-profile-picture")
    @Operation(summary = "Update Profile Picture")
    public ResponseEntity<StaffDetails> updateProfilePicture(HttpServletRequest request, @PathVariable Long staffId, @RequestParam(value = "file", required = false) MultipartFile file) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        StaffDetails updatedStaff = staffMediaService.updateProfilePicture(actor, staffId, file);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/update-registration-certificate")
    @Operation(summary = "Update Registration Certificate")
    public ResponseEntity<StaffDetails> updateRegistrationCertificate(HttpServletRequest request, @PathVariable Long staffId, @RequestParam(value = "file", required = false) MultipartFile file) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        StaffDetails updatedStaff = staffMediaService.updateRegistrationCertificate(actor, staffId, file);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/update-digital-signature")
    @Operation(summary = "Update Digital Signature")
    public ResponseEntity<StaffDetails> updateDigitalSignature(HttpServletRequest request, @PathVariable Long staffId, @RequestParam(value = "file", required = false) MultipartFile file) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        StaffDetails updatedStaff = staffMediaService.updateDigitalSignature(actor, staffId, file);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/update-doctor-profile")
    @Operation(summary = "Update Doctor Profile")
    public ResponseEntity<DoctorDetails> updateDoctorProfile(HttpServletRequest request, @PathVariable Long staffId, @Valid @RequestBody DoctorProfileUpdateReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        DoctorDetails response = staffUpsertService.updateDoctorProfile(actor, staffId, req);
        return ResponseEntity.ok(response);
    }

    //#endregion


    //#region Staff Lifecycle & Security

    @PostMapping("/{staffId}/deactivate")
    @Operation(summary = "Deactivate Staff")
    public ResponseEntity<StaffDetails> deactivateStaff(HttpServletRequest request, @PathVariable("staffId") Long staffId, @Valid @RequestBody DeactivateEntityReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        StaffDetails updatedStaff = staffDeactivateService.deactivateStaff(actor, staffId, req);
        return ResponseEntity.ok(updatedStaff);
    }

    @PostMapping("/{staffId}/change-password")
    @Operation(summary = "Change Staff Password")
    public ResponseEntity<StaffDetails> changeStaffPassword(HttpServletRequest request, @PathVariable Long staffId, @RequestBody @Valid ChangePasswordReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        passwordChangeService.changePassword(actor, UserType.STAFF, staffId, req);
        StaffDetails updatedStaff = staffsQueryService.getStaffDetailsById(actor, staffId);
        return ResponseEntity.ok(updatedStaff);
    }
    //#endregion


    //#region Doctor Fee Management

    @PostMapping("/{staffId}/fees")
    @Operation(summary = "Add Doctor Fee")
    public ResponseEntity<DoctorFeeDetails> addDoctorFeeForDoctor(HttpServletRequest request, @PathVariable Long staffId, @RequestBody @Valid CreateDoctorFeeReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        DoctorFeeDetails createdFee = doctorFeeService.createDoctorFee(actor, staffId, req);
        return ResponseEntity.ok(createdFee);
    }

    @GetMapping("/{staffId}/fees")
    @Operation(summary = "List Doctor Fees")
    public ResponseEntity<List<DoctorFeeListItem>> listDoctorFees(HttpServletRequest request, @PathVariable Long staffId) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        List<DoctorFeeListItem> list = doctorFeeService.listActiveFees(actor, staffId);
        return ResponseEntity.ok(list);
    }

    @PostMapping("/fees")
    @Operation(summary = "Add Doctor Fee (Admin)")
    public ResponseEntity<DoctorFeeDetails> addDoctorFee(HttpServletRequest request, @RequestBody @Valid CreateDoctorFeeReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        DoctorFeeDetails createdFee = doctorFeeService.createDoctorFee(actor, null, req);
        return ResponseEntity.ok(createdFee);
    }

    @PostMapping("/fees/{feeId}/deactivate")
    @Operation(summary = "Deactivate Doctor Fee")
    public ResponseEntity<DoctorFeeDetails> deactivateDoctorFee(HttpServletRequest request, @PathVariable Long feeId, @RequestBody Map<String, String> body) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        String reason = body.get("reason");
        DoctorFeeDetails res = doctorFeeService.deactivateDoctorFee(actor, feeId, reason);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/fees/create-default-for-all")
    @Operation(summary = "Create Default Fees For All Doctors")
    public ResponseEntity<List<DoctorFeeDetails>> createDefaultFeesForAll(HttpServletRequest request) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        List<DoctorFeeDetails> res = doctorFeeService.createDefaultFeesForAllDoctors(actor);
        return ResponseEntity.ok(res);
    }

    //#endregion

//     end point to fetch admin details
    @GetMapping("/admin/contact")
    public ResponseEntity<AdminContactDTO> getAdminContact(HttpServletRequest request) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);

        AdminContactDTO admin = staffsQueryService.getAdminContact();
        return ResponseEntity.ok(admin);
    }
}

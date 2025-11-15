package sentia.aryamba.clinic_mgmt.modules.patientanc.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientanc.entity.ANC;
import sentia.aryamba.clinic_mgmt.modules.patientanc.models.ANCDetails;
import sentia.aryamba.clinic_mgmt.modules.patientanc.models.UpsertANCReq;
import sentia.aryamba.clinic_mgmt.modules.patientanc.service.ANCQueryService;
import sentia.aryamba.clinic_mgmt.modules.patientanc.service.ANCUpsertServices;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleDetail;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.RoleQueryService;

import java.util.List;

@RestController
@RequestMapping("/anc")
@Tag(name = "anc" , description = "curd of anc")
@RequiredArgsConstructor
public class ANCController {

    private final CurrentStaffService currentStaffService;
    private final ANCQueryService roleQueryService;
    private final ANCUpsertServices roleUpsertService;

    // Create a new role
    @PostMapping
    public ResponseEntity<ANCDetails> create(HttpServletRequest request, @RequestBody UpsertANCReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        ANCDetails res = roleUpsertService.createANC(staff, req);
        return ResponseEntity.ok(res);
    }


    // Get role details by id
    @GetMapping("/{ancWomanid}")
    public ResponseEntity<List<ANC>> getById(HttpServletRequest request, @PathVariable("ancWomanid") String ancWomanid) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        List<ANC> res = roleQueryService.getANCDetailById(staff, ancWomanid);
        return ResponseEntity.ok(res);
    }

}

package sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.entity.MedHistEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.models.MedicalHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.models.UpsertMedHistReq;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.service.MedHistQueryService;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.service.MedHistUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleDetail;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.PermissionGroupQueryService;

import java.util.List;

@RestController
@RequestMapping("/medicalhistory")
@RequiredArgsConstructor
public class MedicalHistoryContoller {

    private final CurrentStaffService currentStaffService;
    private final MedHistQueryService medHistQueryService;
    private final MedHistUpsertService medHistUpsertService;




    // Create a new role
    @PostMapping
    public ResponseEntity<MedicalHistoryDetails> create(HttpServletRequest request, @RequestBody UpsertMedHistReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        MedicalHistoryDetails res = medHistUpsertService.createMedHist(staff, req);
        return ResponseEntity.ok(res);
    }


    // Get role details by id
    @GetMapping("/{medWomanid}")
    public ResponseEntity<List<MedHistEntity>> getById(HttpServletRequest request, @PathVariable("medWomanid") String  id) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        List<MedHistEntity> res = medHistQueryService.getMedistById(staff, id);
        return ResponseEntity.ok(res);
    }

}

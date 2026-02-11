package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.MedicalRecordListItem;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.QueryMedicalRecordsListReq;
import sentia.aryamba.clinic_mgmt.modules.patientreports.services.QueryMedicalRecordsListService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

@RestController
@RequestMapping("/medical-records")
@RequiredArgsConstructor
@Validated
@Tag(name = "Medical Records")
public class MedicalRecordsController {

    private final CurrentActorService currentActorService;
    private final QueryMedicalRecordsListService queryMedicalRecordsListService;

    @PostMapping("/query")
    @Operation(summary = "Search medical records with filters")
    public ResponseEntity<PagedRes<MedicalRecordListItem>> queryMedicalRecords(
            HttpServletRequest request,
            @RequestBody QueryMedicalRecordsListReq req
    ) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        PagedRes<MedicalRecordListItem> result = queryMedicalRecordsListService.queryMedicalRecordsList(actor, req);
        return ResponseEntity.ok(result);
    }
}

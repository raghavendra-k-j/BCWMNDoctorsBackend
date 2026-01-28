package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.models.IcdCode;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.models.QueryIcdCodesReq;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.models.QueryIcdCodesRes;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.services.IcdCodeService;

/**
 * Controller for managing ICD-10 codes.
 * Code Review: COMPLETED
 */
@RestController
@RequestMapping("/icd-codes")
@RequiredArgsConstructor
@Validated
@Tag(name = "ICD Codes")
public class IcdCodeController {

    private final IcdCodeService icdCodeService;

    @PostMapping("/query")
    @Operation(summary = "Search ICD codes")
    public ResponseEntity<QueryIcdCodesRes> queryIcdCodes(@RequestBody QueryIcdCodesReq req) {
        QueryIcdCodesRes result = icdCodeService.queryIcdCodes(req);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get ICD code by ID")
    public ResponseEntity<IcdCode> getIcdCodeById(@PathVariable Long id) {
        var result = icdCodeService.getIcdCodeById(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get ICD code by code string")
    public ResponseEntity<IcdCode> getIcdCodeByCode(
            @PathVariable String code,
            @RequestParam(required = false) String version) {
        var result = icdCodeService.getIcdCodeByCode(code, version);
        return ResponseEntity.ok(result);
    }
}

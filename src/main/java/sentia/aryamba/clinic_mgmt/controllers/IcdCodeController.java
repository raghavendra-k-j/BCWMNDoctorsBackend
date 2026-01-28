package sentia.aryamba.clinic_mgmt.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.models.IcdCode;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.models.QueryIcdCodesReq;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.models.QueryIcdCodesRes;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.services.IcdCodeService;

@RestController
@RequestMapping("/icd-codes")
@RequiredArgsConstructor
@Validated
@Tag(name = "ICD-10 Codes")
public class IcdCodeController {

    private final IcdCodeService icdCodeService;

    @PostMapping("/query")
    @Operation(summary = "Search ICD-10 codes")
    public ResponseEntity<QueryIcdCodesRes> queryIcdCodes(@RequestBody QueryIcdCodesReq req) {
        QueryIcdCodesRes result = icdCodeService.queryIcdCodes(req);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get ICD-10 code by ID")
    public ResponseEntity<IcdCode> getIcdCodeById(@PathVariable Long id) {
        var result = icdCodeService.getIcdCodeById(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get ICD-10 code by code string")
    public ResponseEntity<IcdCode> getIcdCodeByCode(
            @PathVariable String code,
            @RequestParam(required = false) String version) {
        var result = icdCodeService.getIcdCodeByCode(code, version);
        return ResponseEntity.ok(result);
    }
}

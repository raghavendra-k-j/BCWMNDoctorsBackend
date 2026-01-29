package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.models.IcdCode;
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

    /**
     * Code Review: COMPLETED
     */
    @GetMapping("/{icdCodeId}")
    @Operation(summary = "Get ICD code by icdCodeId")
    public ResponseEntity<IcdCode> getIcdCodeByIcdCodeId(@PathVariable Long icdCodeId) {
        var result = icdCodeService.getIcdCodeByIcdCodeId(icdCodeId);
        return ResponseEntity.ok(result);
    }

    /**
     * Code Review: COMPLETED
     */
    @GetMapping("/code/{icdCode}")
    @Operation(summary = "Get ICD code by icdCode string and icdVersion")
    public ResponseEntity<IcdCode> getIcdCodeByIcdCode(
            @PathVariable String icdCode,
            @RequestParam String icdVersion) {
        var result = icdCodeService.getIcdCodeByIcdCodeAndVersion(icdCode, icdVersion);
        return ResponseEntity.ok(result);
    }

    /**
     * Code Review: COMPLETED
     */
    @GetMapping("/query")
    @Operation(summary = "Search ICD codes with optional column filter and search mode")
    public ResponseEntity<QueryIcdCodesRes> queryBySearchQueryAndIcdVersion(
            @RequestParam(required = false) String searchQuery,
            @RequestParam String icdVersion,
            @RequestParam(required = false) String column,
            @RequestParam(defaultValue = "simple") String mode,
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "100") int pageSize) {
        QueryIcdCodesRes result = icdCodeService.queryBySearchQueryAndIcdVersion(searchQuery, icdVersion, column, mode, pageNumber, pageSize);
        return ResponseEntity.ok(result);
    }
}

package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.legaldocs.services.ConsentAcceptanceHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageDetails;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageService;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageUpsertReq;

@RestController
@RequestMapping("/facilities/{facilityId}/webpages")
@RequiredArgsConstructor
@Tag(name = "Webpages")
public class WebPageController {

    private final CurrentActorService currentActorService;
    private final WebPageService webPageService;
    private final ConsentAcceptanceHelperService consentAcceptanceHelperService;

    @PostMapping("/id/{webpageId}/update")
    @Operation(summary = "Update Webpage by ID")
    public ResponseEntity<WebPageDetails> updateWebPage(
            HttpServletRequest request,
            @PathVariable Long facilityId,
            @PathVariable Long webpageId,
            @Valid @RequestBody WebPageUpsertReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        req.setWebpageId(webpageId);
        WebPageDetails updated = webPageService.updateWebpage(actor, facilityId, webpageId, req);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/id/{webpageId}")
    @Operation(summary = "Get Webpage by ID")
    public ResponseEntity<WebPageDetails> getWebPageById(
            HttpServletRequest request,
            @PathVariable Long facilityId,
            @PathVariable Long webpageId) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        WebPageDetails details = webPageService.getWebpageById(facilityId, webpageId);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/slug/{webpageSlug}")
    @Operation(summary = "Get Webpage by Slug")
    public ResponseEntity<WebPageDetails> getWebPageBySlug(
            HttpServletRequest request,
            @PathVariable Long facilityId,
            @PathVariable String webpageSlug) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        WebPageDetails details = webPageService.getWebpageByFacilityAndSlug(facilityId, webpageSlug);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/consent-document")
    @Operation(summary = "Get Consent Document for Current Actor")
    public ResponseEntity<WebPageDetails> getConsentDocument(HttpServletRequest request, @PathVariable Long facilityId, @RequestParam("userType") String userTypeStr) {
        UserType userType = UserType.requireFromValue(userTypeStr);
        WebPageDetails details = consentAcceptanceHelperService.getConsentDocumentForUserType(facilityId, userType);
        return ResponseEntity.ok(details);
    }
}

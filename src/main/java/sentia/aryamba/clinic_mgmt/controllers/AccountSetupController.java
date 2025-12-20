package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.commons.services.RequestMetaDataHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.session.services.AccountSetupService;

@RestController
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Account Setup", description = "Operations related to staff and patient account setup")
@RequestMapping("/account-setup")
public class AccountSetupController {

    private final AccountSetupService accountSetupService;
    private final RequestMetaDataHelper requestMetaDataHelper;

    @Operation(
            summary = "Get Account Setup Token Details",
            description = "Retrieves account setup information for a given token, including user type, masked contact details, setup completion status, and token expiration"
    )
    @GetMapping("/tokens/{token}")
    public ResponseEntity<AccountSetupData> getTokenDetails(
            @PathVariable String token,
            @RequestParam Long facilityId
    ) {
        AccountSetupToken setupToken = new AccountSetupToken();
        setupToken.setToken(token);
        setupToken.setFacilityId(facilityId);

        AccountSetupData setupData = accountSetupService.getAccountSetupData(setupToken);
        return ResponseEntity.ok(setupData);
    }

    @Operation(
            summary = "Complete Account Setup",
            description = "Completes the account setup by setting the initial password, accepting terms and conditions, and creating an authenticated session. Returns login credentials with auth token."
    )
    @PostMapping("/complete")
    public ResponseEntity<AccountSetupRes> completeSetup(
            HttpServletRequest request,
            @Valid @RequestBody AccountSetupReq req
    ) {
        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(request);
        AccountSetupRes response = accountSetupService.completeAccountSetup(metadata, req);
        return ResponseEntity.ok(response);
    }

}

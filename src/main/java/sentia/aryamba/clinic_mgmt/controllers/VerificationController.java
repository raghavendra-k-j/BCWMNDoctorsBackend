package sentia.aryamba.clinic_mgmt.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.commons.services.RequestMetaDataHelper;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.verification.services.EmailVerificationService;


@RestController
@RequestMapping("/verification")
@RequiredArgsConstructor
public class VerificationController {

    private final EmailVerificationService emailVerificationService;
    private final RequestMetaDataHelper requestMetaDataHelper;
    private final CurrentActorService currentActorService;


}

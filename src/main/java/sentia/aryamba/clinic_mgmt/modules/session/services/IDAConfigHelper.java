package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;

/**
 * Service for managing Identity (Onboarding/Setup) and Access (Auth/Recovery) configurations.
 */
@Service
@RequiredArgsConstructor
public class IDAConfigHelper {

    private final ConfigService configService;
}
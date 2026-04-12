package sentia.aryamba.clinic_mgmt.modules.authentication.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import sentia.aryamba.clinic_mgmt.modules.authentication.constants.AuthConfigKeys;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthConfigHelperTest {

    private static final Long FACILITY_ID = 1001L;

    @Mock
    private ConfigService configService;

    @Test
    void getSessionTtlMinutes_usesConfiguredStaffValue() {
        AuthConfigHelper helper = new AuthConfigHelper(configService);
        when(configService.getIntegerValue(FACILITY_ID, AuthConfigKeys.AUTH_STAFF_SESSION_TTL_MINUTES))
                .thenReturn(Optional.of(90));

        int ttlMinutes = helper.getSessionTtlMinutes(FACILITY_ID, UserType.STAFF);

        assertEquals(90, ttlMinutes);
    }

    @Test
    void getSessionTtl_usesDefaultPatientValueWhenMissing() {
        AuthConfigHelper helper = new AuthConfigHelper(configService);
        when(configService.getIntegerValue(FACILITY_ID, AuthConfigKeys.AUTH_PATIENT_SESSION_TTL_MINUTES))
                .thenReturn(Optional.empty());

        Duration ttl = helper.getSessionTtl(FACILITY_ID, UserType.PATIENT);

        assertEquals(Duration.ofMinutes(1440), ttl);
    }

    @Test
    void getStaffSessionTtlMinutes_rejectsNonPositiveValues() {
        AuthConfigHelper helper = new AuthConfigHelper(configService);
        when(configService.getIntegerValue(FACILITY_ID, AuthConfigKeys.AUTH_STAFF_SESSION_TTL_MINUTES))
                .thenReturn(Optional.of(0));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> helper.getStaffSessionTtlMinutes(FACILITY_ID)
        );

        assertEquals(
                "Invalid session TTL minutes for facility 1001 and key auth.staff.session-ttl-minutes: 0",
                ex.getMessage()
        );
    }
}

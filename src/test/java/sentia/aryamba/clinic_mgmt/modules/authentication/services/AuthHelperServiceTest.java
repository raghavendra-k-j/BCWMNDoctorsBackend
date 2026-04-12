package sentia.aryamba.clinic_mgmt.modules.authentication.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import sentia.aryamba.clinic_mgmt.config.AuthConfig;
import sentia.aryamba.clinic_mgmt.config.PatientConfig;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.LoginRes;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.security.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.repos.LoginSessionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthHelperServiceTest {

    @Mock
    private StaffRepo staffRepo;
    @Mock
    private PatientRepo patientRepo;
    @Mock
    private RoleRepo roleRepo;
    @Mock
    private AuthConfig authConfig;
    @Mock
    private PasswordService passwordService;
    @Mock
    private StaffConfig staffConfig;
    @Mock
    private PatientConfig patientConfig;
    @Mock
    private AuthConfigHelper authConfigHelper;
    @Mock
    private LoginSessionRepo sessionRepo;
    @Mock
    private UIDService uidService;
    @Mock
    private AuthDtoBuilder authDtoBuilder;

    @Test
    void createLoginSession_usesFacilityConfiguredStaffTtl() {
        AuthHelperService service = buildService();
        StaffEntity staff = new StaffEntity();
        staff.setStaffId(11L);
        staff.setFacilityId(101L);
        RoleEntity role = new RoleEntity();
        RequestMetadata metadata = new RequestMetadata("127.0.0.1", "JUnit");
        LoginRes loginRes = new LoginRes();
        ArgumentCaptor<LoginSessionEntity> sessionCaptor = ArgumentCaptor.forClass(LoginSessionEntity.class);
        LocalDateTime before = LocalDateTime.now();

        when(staffConfig.isLogoutAllSessionsOnNewLogin()).thenReturn(false);
        when(authConfigHelper.getSessionTtl(101L, UserType.STAFF)).thenReturn(Duration.ofMinutes(90));
        when(uidService.generateUID()).thenReturn("session-secret");
        when(sessionRepo.save(any(LoginSessionEntity.class))).thenAnswer(invocation -> {
            LoginSessionEntity session = invocation.getArgument(0);
            session.setSessionId(501L);
            return session;
        });
        when(authDtoBuilder.buildLoginRes(eq(staff), eq(role), any(LoginSessionEntity.class))).thenReturn(loginRes);

        service.createLoginSession(staff, role, "staff@example.com", metadata);

        LocalDateTime after = LocalDateTime.now();
        verify(authConfigHelper).getSessionTtl(101L, UserType.STAFF);
        verify(sessionRepo).save(sessionCaptor.capture());
        LoginSessionEntity savedSession = sessionCaptor.getValue();
        assertTrue(!savedSession.getExpiresAt().isBefore(before.plusMinutes(90)));
        assertTrue(!savedSession.getExpiresAt().isAfter(after.plusMinutes(90)));
    }

    @Test
    void createTokenLoginSession_usesFacilityConfiguredPatientTtl() {
        AuthHelperService service = buildService();
        PatientEntity patient = new PatientEntity();
        patient.setPatientId("PAT-1");
        patient.setFacilityId(202L);
        RequestMetadata metadata = new RequestMetadata("127.0.0.1", "JUnit");
        LoginRes loginRes = new LoginRes();
        ArgumentCaptor<LoginSessionEntity> sessionCaptor = ArgumentCaptor.forClass(LoginSessionEntity.class);
        LocalDateTime before = LocalDateTime.now();

        when(authConfigHelper.getSessionTtl(202L, UserType.PATIENT)).thenReturn(Duration.ofMinutes(45));
        when(uidService.generateUID()).thenReturn("token-session-secret");
        when(sessionRepo.save(any(LoginSessionEntity.class))).thenAnswer(invocation -> {
            LoginSessionEntity session = invocation.getArgument(0);
            session.setSessionId(601L);
            return session;
        });
        when(authDtoBuilder.buildLoginRes(eq(patient), isNull(), any(LoginSessionEntity.class))).thenReturn(loginRes);

        service.createTokenLoginSession(patient, null, "token-identifier", metadata);

        LocalDateTime after = LocalDateTime.now();
        verify(authConfigHelper).getSessionTtl(202L, UserType.PATIENT);
        verify(sessionRepo).save(sessionCaptor.capture());
        LoginSessionEntity savedSession = sessionCaptor.getValue();
        assertTrue(!savedSession.getExpiresAt().isBefore(before.plusMinutes(45)));
        assertTrue(!savedSession.getExpiresAt().isAfter(after.plusMinutes(45)));
    }

    private AuthHelperService buildService() {
        return new AuthHelperService(
                staffRepo,
                patientRepo,
                roleRepo,
                authConfig,
                passwordService,
                staffConfig,
                patientConfig,
                authConfigHelper,
                sessionRepo,
                uidService,
                authDtoBuilder
        );
    }
}

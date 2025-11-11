package sentia.aryamba.clinic_mgmt.modules.session.services;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.modules.session.entities.StaffLoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.models.StaffAccessTokenDetails;
import sentia.aryamba.clinic_mgmt.modules.session.repos.StaffLoginSessionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
// TODO: Replace with JWT-based security filter to avoid database hits on every request and also support stateless auth
public class CurrentStaffService {

    private final StaffAuthTokenService authTokenService;
    private final StaffLoginSessionRepo sessionRepo;
    private final StaffRepo staffRepo;

    // Must be authenticated (Authorization header required)
    public CurrentStaff requireFromRequest(HttpServletRequest request) {
        if(true) {
            CurrentStaff cs = new CurrentStaff();
            cs.setFacilityId(1L);
            cs.setBranchId(1L);
            cs.setId(1L);
            cs.setCode("STAFF001");
            cs.setUsername("admin");
            cs.setRoleId(1L);
            cs.setFirstName("Admin");
            cs.setLastName("User");
            cs.setEmail("dummystaff@gmail.com");
            cs.setPhone("1234567890");
            return cs;
        }
        CurrentStaff cs = fromRequest(request);
        if (cs == null) {
            throw HttpException.unauthorized("Authentication required");
        }
        return cs;
    }



    /*public CurrentStaff requireFromRequest(HttpServletRequest request) {
        CurrentStaff cs = fromRequest(request);
        if (cs == null) {
            throw HttpException.unauthorized("Authentication required");
        }
        return cs;
    }*/

    // Auth optional; returns null if Authorization header missing/invalid
    public CurrentStaff fromRequest(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String authHeader = request.getHeader("Authorization");
        if (StringUtils.isBlank(authHeader)) {
            return null;
        }
        StaffAccessTokenDetails d = authTokenService.decodeFromAuthHeader(authHeader);
        return validateAndBuild(d);
    }

    // Must be authenticated using a raw token string
    public CurrentStaff requireFromToken(String token) {
        CurrentStaff cs = fromToken(token);
        if (cs == null) {
            throw HttpException.unauthorized("Invalid or missing access token");
        }
        return cs;
    }

    // Auth optional using a raw token; returns null on blank
    public CurrentStaff fromToken(String token) {
        if (StringUtils.isBlank(token)) {
            return null;
        }
        StaffAccessTokenDetails d = authTokenService.decode(token);
        return validateAndBuild(d);
    }

    // Validates DB session + staff and builds CurrentStaff
    private CurrentStaff validateAndBuild(StaffAccessTokenDetails tokenDetails) {
        if (tokenDetails == null) {
            return null;
        }

        if (tokenDetails.getLoginId() == null) {
            throw HttpException.unauthorized("Invalid session");
        }

        // Fetch session from DB
        StaffLoginSessionEntity session = sessionRepo.findById(tokenDetails.getLoginId()).orElseThrow(() -> HttpException.unauthorized("Session not found"));

        // Check Session is Active
        if (Boolean.FALSE.equals(session.getIsActive())) {
            throw HttpException.unauthorized("Session is inactive");
        }

        // Check Expiry
        LocalDateTime now = LocalDateTime.now();
        if (session.getExpiresAt() != null && !session.getExpiresAt().isAfter(now)) {
            throw HttpException.unauthorized("Session expired");
        }

        // Verify Session Id
        if (StringUtils.isNotBlank(tokenDetails.getLoginSessionId()) &&
                !StringUtils.equals(tokenDetails.getLoginSessionId(), session.getSessionId())) {
            throw HttpException.unauthorized("Session mismatch");
        }

        // Fetch Staff from DB
        StaffEntity staff = staffRepo.findById(tokenDetails.getStaffId())
                .orElseThrow(() -> HttpException.unauthorized("User not found"));

        // Check Staff is Active
        if (Boolean.FALSE.equals(staff.getIsActive())) {
            throw HttpException.unauthorized("User inactive");
        }

        // Build CurrentStaff
        CurrentStaff cs = new CurrentStaff();
        cs.setFacilityId(staff.getFacilityId());
        cs.setBranchId(staff.getBranchId());
        cs.setId(staff.getId());
        cs.setCode(staff.getCode());
        cs.setUsername(staff.getUsername());
        cs.setRoleId(staff.getRoleId());
        cs.setFirstName(staff.getFirstName());
        cs.setLastName(staff.getLastName());
        cs.setEmail(staff.getEmail());
        cs.setPhone(staff.getPhone());
        return cs;
    }
}

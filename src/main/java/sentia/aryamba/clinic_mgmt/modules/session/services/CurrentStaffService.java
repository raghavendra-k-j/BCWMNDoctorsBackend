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

    public CurrentStaff fromRequest(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        String authHeader = request.getHeader("Authorization");
        if (StringUtils.isBlank(authHeader)) {
            return null;
        }

        StaffAccessTokenDetails details;
        try {
            details = authTokenService.decodeFromAuthHeader(authHeader);
        } catch (IllegalArgumentException ex) {
            return null;
        }

        return validateAndBuild(details);
    }

    public CurrentStaff requireFromToken(String token) {
        CurrentStaff cs = fromToken(token);
        if (cs == null) {
            throw HttpException.unauthorized("Invalid or missing access token");
        }
        return cs;
    }

    public CurrentStaff fromToken(String token) {
        if (StringUtils.isBlank(token)) {
            return null;
        }

        StaffAccessTokenDetails details;
        try {
            details = authTokenService.decode(token);
        } catch (IllegalArgumentException ex) {
            return null;
        }

        return validateAndBuild(details);
    }

    private CurrentStaff validateAndBuild(StaffAccessTokenDetails tokenDetails) {
        if (tokenDetails == null) {
            return null;
        }

        if (tokenDetails.getSessionId() == null) {
            throw HttpException.unauthorized("Invalid session");
        }

        StaffLoginSessionEntity session = sessionRepo.findById(tokenDetails.getSessionId())
                .orElseThrow(() -> HttpException.unauthorized("Session not found"));

        if (Boolean.FALSE.equals(session.getIsActive()) || session.getLogoutAt() != null) {
            throw HttpException.unauthorized("Session is inactive");
        }

        LocalDateTime now = LocalDateTime.now();
        if (session.getExpiresAt() != null && !session.getExpiresAt().isAfter(now)) {
            throw HttpException.unauthorized("Session expired");
        }

        if (StringUtils.isNotBlank(tokenDetails.getSessionSecretKey())
                && !StringUtils.equals(tokenDetails.getSessionSecretKey(), session.getSecretKey())) {
            throw HttpException.unauthorized("Session mismatch");
        }

        StaffEntity staff = staffRepo.findById(tokenDetails.getStaffId())
                .orElseThrow(() -> HttpException.unauthorized("User not found"));

        if (Boolean.FALSE.equals(staff.getIsActive())) {
            throw HttpException.unauthorized("User inactive");
        }

        if (tokenDetails.getFacilityId() != null
                && !tokenDetails.getFacilityId().equals(staff.getFacilityId())) {
            throw HttpException.unauthorized("Facility mismatch");
        }

        if (tokenDetails.getBranchId() != null
                && !tokenDetails.getBranchId().equals(staff.getBranchId())) {
            throw HttpException.unauthorized("Branch mismatch");
        }

        CurrentStaff cs = new CurrentStaff();
        cs.setFacilityId(staff.getFacilityId());
        cs.setBranchId(staff.getBranchId());
        cs.setId(staff.getStaffId());
        cs.setCode(staff.getStaffCode());
        cs.setUsername(staff.getUsername());
        cs.setRoleId(staff.getRoleId());
        cs.setFirstName(staff.getFirstName());
        cs.setLastName(staff.getLastName());
        cs.setEmail(staff.getEmail());
        cs.setPhone(staff.getPhone());
        return cs;
    }
}

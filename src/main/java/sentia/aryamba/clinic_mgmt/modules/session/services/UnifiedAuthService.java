package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.LoginReq;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.LoginRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;

@Service
@RequiredArgsConstructor
public class UnifiedAuthService {

    private final StaffAuthService staffAuthService;
    private final PatientAuthService patientAuthService;

    public LoginRes login(RequestMetadata metadata, LoginReq req) {
        if (req.getUserType().isStaff()) {
            StaffLoginReq staffReq = new StaffLoginReq(req.getFacilityId(), req.getIdentifier(), req.getPassword());
            StaffLoginRes staffRes = staffAuthService.login(metadata, staffReq);
            LoginRes res = new LoginRes();
            res.setUser(staffRes.getUser());
            res.setAuthToken(staffRes.getAuthToken());
            return res;
        } else {
            PatientLoginReq patientReq = new PatientLoginReq(req.getFacilityId(), req.getIdentifier(), req.getPassword());
            PatientLoginRes patientRes = patientAuthService.login(metadata, patientReq);
            LoginRes res = new LoginRes();
            res.setUser(patientRes.getUser());
            res.setAuthToken(patientRes.getAuthToken());
            return res;
        }
    }

    public void logout(AccessTokenDetails details) {
        if (details.isStaff()) {
            staffAuthService.logout(details);
        } else {
            patientAuthService.logout(details);
        }
    }

    public SessionUser getSessionDetails(AccessTokenDetails details) {
        if (details.isStaff()) {
            return staffAuthService.getSessionDetails(details);
        } else {
            return patientAuthService.getSessionDetails(details);
        }
    }
}

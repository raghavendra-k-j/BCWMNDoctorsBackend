package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.session.models.PatientOnboardingContext;
import sentia.aryamba.clinic_mgmt.modules.session.models.StaffOnboardingContext;

@Service
@RequiredArgsConstructor
public class OnboardingService {

    public StaffOnboardingContext getStaffOnboardingContext(Long staffId) {
        return new StaffOnboardingContext();
    }

    public PatientOnboardingContext getPatientOnboardingContext(Long patientId) {
        return new PatientOnboardingContext();
    }

    public boolean isPatientOnboardingCompleted(Long patientId) {
        return false;
    }

    public boolean isStaffOnboardingCompleted(Long staffId) {
        return false;
    }

}

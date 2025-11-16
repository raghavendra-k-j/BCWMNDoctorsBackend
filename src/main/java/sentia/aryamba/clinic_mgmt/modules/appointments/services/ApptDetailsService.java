package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import java.util.Objects;

@RequiredArgsConstructor
@Service
public class ApptDetailsService {

    private final ApptRepo apptRepo;
    private final ApptDetailsHelper apptDetailsHelper;
    private final StaffAccessService staffAccessService;

    public ApptDetails getApptDetailsById(CurrentStaff staff, Long apptId) {
        staffAccessService.ensureAuthorized(staff);
        Objects.requireNonNull(apptId, "apptId is required");
        ApptEntity apptEntity = apptRepo.findById(apptId).orElseThrow();
        return apptDetailsHelper.buildApptDetails(apptEntity);
    }

}

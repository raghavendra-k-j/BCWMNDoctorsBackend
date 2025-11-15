package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;

@Service
@RequiredArgsConstructor
public class ApptDetailsHelper {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;

    public ApptDetails buildApptDetails(ApptEntity apptEntity) {
        ApptDetails apptDetails = new ApptDetails();
        apptDetails.setApptId(apptEntity.getApptId());
        apptDetails.setApptCode(apptEntity.getApptCode());
        return apptDetails;
    }

}


package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
 
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptMappingService;

@Service
@RequiredArgsConstructor
public class ApptDetailsHelper {

    private final ApptMappingService apptMappingService;

    public ApptDetails buildApptDetails(ApptEntity apptEntity) {
        return apptMappingService.toApptDetails(apptEntity);
    }

}


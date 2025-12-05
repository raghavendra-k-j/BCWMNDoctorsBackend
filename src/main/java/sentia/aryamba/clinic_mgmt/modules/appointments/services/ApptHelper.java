package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApptHelper {

    private final ApptRepo apptRepo;

    public ApptEntity findById(Long apptId) {
        return apptRepo.findById(apptId).orElse(null);
    }

    public ApptEntity requiredById(Long apptId) {
        var appEntity = findById(apptId);
        if (appEntity == null) {
            throw new RuntimeException("Appointment not found with ID: " + apptId);
        }
        return appEntity;
    }

}

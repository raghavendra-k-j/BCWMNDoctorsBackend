package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptPaymentInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.Objects;

@RequiredArgsConstructor
@Service
@Validated
public class ApptDetailsService {

    private final ApptRepo apptRepo;
    private final ApptDetailsHelper apptDetailsHelper;
    private final StaffAccessService staffAccessService;
    private final ApptPaymentRepo apptPaymentRepo;

    public ApptDetails getApptDetailsById(CurrentActor actor, Long apptId) {
        Objects.requireNonNull(apptId, "apptId is required");
        ApptEntity apptEntity = apptRepo.findById(apptId).orElseThrow();
        return apptDetailsHelper.buildApptDetails(apptEntity);
    }

    public ApptPaymentInfo getApptPaymentInfo(@Valid Long apptId) {
        ApptPaymentEntity apptPaymentEntity = apptPaymentRepo.findFirstByApptId(apptId).orElse(null);
        if (apptPaymentEntity == null) {
            return null;
        }
        return apptDetailsHelper.buildPaymentInfo(apptPaymentEntity);
    }


    public ApptDetails findById(Long apptId) {
        ApptEntity apptEntity = apptRepo.findById(apptId).orElse(null);
        if (apptEntity == null) {
            return null;
        }
        return apptDetailsHelper.buildApptDetails(apptEntity);
    }

    public ApptDetails requiredById(Long apptId) {
        ApptDetails apptDetails = findById(apptId);
        if (apptDetails == null) {
            throw new RuntimeException("Appointment not found with ID: " + apptId);
        }
        return apptDetails;
    }


}

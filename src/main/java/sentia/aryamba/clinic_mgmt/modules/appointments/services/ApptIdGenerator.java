package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppIdGenerator;

/**
 * Service to generate custom 12-digit IDs for Appointments and Payments.
 * Delegates to the common AppIdGenerator for the core logic.
 */
@Service
@RequiredArgsConstructor
public class ApptIdGenerator {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final AppIdGenerator appIdGenerator;

    /**
     * Generates a unique 12-digit ID for a new appointment.
     */
    public Long generateUniqueApptId() {
        return appIdGenerator.generateUniqueId(apptRepo::findExistingIdsByIdIn, "Appointment");
    }

    /**
     * Generates a unique 12-digit ID for a new appointment payment.
     */
    public Long generateUniquePaymentId() {
        return appIdGenerator.generateUniqueId(apptPaymentRepo::findExistingIdsByIdIn, "ApptPayment");
    }
}

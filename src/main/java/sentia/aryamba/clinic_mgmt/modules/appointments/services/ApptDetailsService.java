package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptPaymentInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentPatient;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.util.Objects;

@RequiredArgsConstructor
@Service
@Validated
public class ApptDetailsService {

    private final ApptRepo apptRepo;
    private final ApptDetailsHelper apptDetailsHelper;
    private final StaffAccessService staffAccessService;
    private final ApptPaymentRepo apptPaymentRepo;
    private final AppMessageSource ms;

    /**
     * Gets appointment details by ID.
     * Staff can view any appointment in their facility with ONLINE_APPOINTMENTS_VIEW permission.
     * Patient can only view their own appointments.
     */
    public ApptDetails getApptDetailsById(CurrentActor actor, @NotNull Long apptId) {
        Objects.requireNonNull(apptId, "apptId is required");

        // If actor is null, return full details without restrictions (temporary)
        if (actor == null) {
            ApptEntity appt = apptRepo.findById(apptId).orElse(null);
            if (appt == null) {
                throw HttpException.fromError(HttpError.notFound(ms.get(MApptMgmt.appt_not_found_error_detail)));
            }
            return apptDetailsHelper.buildApptDetails(appt);
        }

        Long facilityId = actor.getFacilityId();

        // Fetch appointment and validate access
        ApptEntity appt = apptRepo.findByFacilityIdAndApptId(facilityId, apptId).orElse(null);
        if (appt == null) {
            throw HttpException.fromError(HttpError.notFound(ms.get(MApptMgmt.appt_not_found_error_detail)));
        }

        // Patient can only view their own appointments
        if (actor.getType().isPatient()) {
            CurrentPatient patient = (CurrentPatient) actor;
            if (!appt.getPatientId().equals(patient.getId())) {
                throw HttpException.fromError(HttpError.forbidden(ms.get(MApptMgmt.appt_not_found_error_detail)));
            }
        }

        // Staff need ONLINE_APPOINTMENTS_VIEW permission
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission((CurrentStaff) actor, Permissions.ONLINE_APPOINTMENTS_VIEW);
        }

        return apptDetailsHelper.buildApptDetails(appt);
    }

    /**
     * Gets payment info for an appointment.
     * Staff can view any appointment in their facility.
     * Patient can only view their own appointments.
     */
    public ApptPaymentInfo getApptPaymentInfo(CurrentActor actor, @NotNull Long apptId) {
        // If actor is null, return payment info without restrictions (temporary)
        if (actor == null) {
            ApptEntity appt = apptRepo.findById(apptId).orElse(null);
            if (appt == null) {
                throw HttpException.fromError(HttpError.notFound(ms.get(MApptMgmt.appt_not_found_error_detail)));
            }
            ApptPaymentEntity apptPaymentEntity = apptPaymentRepo.findFirstByApptId(apptId).orElse(null);
            if (apptPaymentEntity == null) {
                return null;
            }
            return apptDetailsHelper.buildPaymentInfoOrNull(apptPaymentEntity);
        }

        Long facilityId = actor.getFacilityId();

        // Fetch appointment and validate access
        ApptEntity appt = apptRepo.findByFacilityIdAndApptId(facilityId, apptId).orElse(null);
        if (appt == null) {
            throw HttpException.fromError(HttpError.notFound(ms.get(MApptMgmt.appt_not_found_error_detail)));
        }

        // Patient can only view their own appointments
        if (actor.getType().isPatient()) {
            CurrentPatient patient = (CurrentPatient) actor;
            if (!appt.getPatientId().equals(patient.getId())) {
                throw HttpException.fromError(HttpError.forbidden(ms.get(MApptMgmt.appt_not_found_error_detail)));
            }
        }

        // Staff need ONLINE_APPOINTMENTS_VIEW permission
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission((CurrentStaff) actor, Permissions.ONLINE_APPOINTMENTS_VIEW);
        }

        ApptPaymentEntity apptPaymentEntity = apptPaymentRepo.findFirstByApptId(apptId).orElse(null);
        if (apptPaymentEntity == null) {
            return null;
        }
        return apptDetailsHelper.buildPaymentInfoOrNull(apptPaymentEntity);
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


package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.VerifySlotAvailabilityReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;

import java.time.LocalDateTime;

/**
 * Service for verifying slot availability before appointment booking.
 * Validates slot existence, status, booking window, and patient overlap.
 */
@Service
@Validated
@RequiredArgsConstructor
public class SlotAvailabilityService {

    private final AppSlotBookingHelper appSlotBookingHelper;
    private final AppMessageSource ms;
    private final DateTimeUtils dateTimeUtils;

    /**
     * Verifies if a slot is available for booking.
     *
     * @param actor The current actor making the request
     * @param req   The request containing slotId and optional patientId
     * @return true if the slot is available for booking
     * @throws HttpException if the slot is not available with appropriate error details
     */
    @Transactional
    public boolean verifySlotAvailability(@NotNull CurrentActor actor, @NotNull VerifySlotAvailabilityReq req) {
        Long facilityId = actor.getFacilityId();
        Long slotId = req.getSlotId();
        LocalDateTime now = LocalDateTime.now();

        // 1. Validate slot availability (existence, status, booking window)
        ResEither<HttpError, DoctorSlotEntity> result =
                appSlotBookingHelper.fetchAndVerifyBookableSlot(facilityId, slotId, now, false);

        if (result.isError()) {
            throw failSlotVerify(result.getError());
        }

        // 2. Check patient overlap if patientId is provided/determined
        String patientId = resolvePatientId(actor, req);
        if (patientId != null) {
            DoctorSlotEntity slot = result.getValue();
            ApptEntity conflict = appSlotBookingHelper.findConflictingPatientAppt(
                    patientId, slot.getStartsAt(), slot.getEndsAt(), null);

            if (conflict != null) {
                String formattedStart = dateTimeUtils.fmtDateTime(conflict.getStartsAt());
                String formattedEnd = dateTimeUtils.fmtTime(conflict.getEndsAt());
                throw failSlotVerify(HttpError.conflict(ms.get(MApptMgmt.common_patient_overlap_detail, formattedStart, formattedEnd)));
            }
        }

        return true;
    }

    //#region Helper Methods

    /**
     * Resolves the patient ID for overlap checking.
     * For patient actors, uses their own ID.
     * For staff actors, uses the provided patientId from request.
     */
    private String resolvePatientId(CurrentActor actor, VerifySlotAvailabilityReq req) {
        if (actor.getType().isPatient()) {
            return actor.getActorId();
        }
        return req.getPatientId();
    }

    //#endregion


    //#region Error Helper

    /**
     * Helper method to wrap HttpError into an HttpException with a standardized title.
     */
    private HttpException failSlotVerify(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.verify_slot_availability_failed_title), error);
    }

    //#endregion
}

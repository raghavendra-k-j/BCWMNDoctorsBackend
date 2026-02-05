package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDerivedPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDerivedStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptListItem;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListRes;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListRes.ApptDerivedStatusCount;
import sentia.aryamba.clinic_mgmt.modules.appointments.projs.ApptListItemProj;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.QueryApptListRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;

/**
 * Service for querying appointments with advanced filtering.
 */
@Service
@RequiredArgsConstructor
@Validated
public class QueryApptListService {

    private final QueryApptListRepo queryApptListRepo;
    private final ApptStatusResolver apptStatusResolver;
    private final StaffAccessService staffAccessService;
    private final DoctorRepo doctorRepo;

    public QueryApptListRes queryApptList(
            @NotNull CurrentActor actor,
            @NotNull @Valid QueryApptListReq req
    ) {
        checkPermissions(actor, req);
        req.normalizePageParams();

        boolean includeDoctorSearch = true;
        if (actor.getType().isStaff() && doctorRepo.existsById(actor.asStaff().getId())) {
             includeDoctorSearch = false;
        }

        PagedDbRes<ApptListItemProj> dbRes = queryApptListRepo.queryApptList(
                actor.getFacilityId(),
                req,
                includeDoctorSearch
        );

        LocalDateTime now = LocalDateTime.now();
        List<ApptListItem> items = dbRes.getContent().stream()
                .map(proj -> mapToApptListItem(proj, now))
                .toList();

        // Get status counts (uses same base filters, excluding derived status/payment status filters)
        ApptDerivedStatusCount statusCounts = queryApptListRepo.getStatusCounts(
                actor.getFacilityId(),
                req,
                includeDoctorSearch
        );

        return new QueryApptListRes(
                items,
                dbRes.getTotalElements(),
                req.getPageNumber(),
                req.getPageSize(),
                statusCounts
        );
    }


    private void checkPermissions(CurrentActor actor, QueryApptListReq req) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), Permissions.ONLINE_APPOINTMENTS_VIEW);
        } else if (actor.getType().isPatient()) {
            if (req.getPatientId() != null && !req.getPatientId().equals(actor.getActorId())) {
                throw new IllegalArgumentException("Patients can only view their own appointments");
            }
            req.setPatientId(actor.getActorId());
        }
    }


    private ApptListItem mapToApptListItem(ApptListItemProj proj, LocalDateTime now) {
        ApptListItem dto = new ApptListItem();

        // Basic Appointment Info
        dto.setApptId(proj.getApptId());
        dto.setStatus(proj.getStatus());
        dto.setHoldExpiresAt(proj.getHoldExpiresAt());

        // Compute Derived Status
        ApptDerivedStatus derivedStatus = apptStatusResolver.resolveApptStatus(
                proj.getStatus(),
                proj.getHoldExpiresAt(),
                now
        );
        dto.setDerivedStatus(derivedStatus);

        // Patient Info
        dto.setPatientId(proj.getPatientId());
        dto.setPatientName(proj.getPatientName());
        dto.setPatientProfilePictureUrl(proj.getPatientProfilePictureUrl());

        // Doctor Info
        dto.setDoctorId(proj.getDoctorId());
        dto.setDoctorSalutation(proj.getDoctorSalutation());
        dto.setDoctorFirstName(proj.getDoctorFirstName());
        dto.setDoctorLastName(proj.getDoctorLastName());
        dto.setDoctorProfilePictureUrl(proj.getDoctorProfilePictureUrl());
        dto.setDoctorSpeciality(proj.getDoctorSpeciality());

        // Slot Info
        dto.setSlotStartsAt(proj.getSlotStartsAt());
        dto.setSlotEndsAt(proj.getSlotEndsAt());

        // Payment Info
        dto.setPaymentStatus(proj.getPaymentStatus());
        dto.setIsFreeAppointment(proj.getIsFreeAppointment());

        // Compute Derived Payment Status
        ApptDerivedPaymentStatus derivedPaymentStatus = apptStatusResolver.resolveApptPaymentStatus(
                proj.getHoldExpiresAt(),
                now,
                Boolean.TRUE.equals(proj.getIsFreeAppointment()),
                proj.getPaymentStatus(),
                proj.getRefundedAmount()
        );
        dto.setDerivedPaymentStatus(derivedPaymentStatus);

        // Medical Records Info
        dto.setHasMedicalRecordsToUpload(proj.getHasMedicalRecordsToUpload());
        dto.setIsMedicalRecordsUploaded(proj.getIsMedicalRecordsUploaded());

        // Audit Info
        dto.setCreatedAt(proj.getCreatedAt());

        return dto;
    }
}


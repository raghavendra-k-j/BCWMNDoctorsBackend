package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.projs.ApptListItemProj;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorAvailabilityRepository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorTimeslotRepository;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.repo.QueryBookedApptListRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TimeSlotService {

    private final DoctorTimeslotRepository doctorTimeslotRepository;
    private final ApptRepo apptRepo;
    private final StaffAccessService staffAccessService;
    QueryBookedApptListRepo bookedQueryApptRepo;
    private final DoctorAvailabilityRepository doctorAvailabilityRepository;


    public boolean areSlotsBooked(CurrentActor actor,Long doctorId, LocalDateTime start, LocalDateTime end) {

        checkPermissions(actor);
        String[] status = new String[]{"Booked","On Hold"};

        return doctorTimeslotRepository
                .existsByDoctorIdAndStatusInAndIsActiveTrueAndSlotStartBetweenAndSlotStartGreaterThanEqual(
                        doctorId,status,
                        start,
                        end, LocalDateTime.now());
    }

    public boolean checkByFaclityAreSlotsBooked(CurrentActor actor, Long facilityId, LocalDateTime start, LocalDateTime end)
    {
        checkPermissions(actor);
        String[] status = new String[]{"Booked","On Hold"};

        return doctorTimeslotRepository.existsByFacilityIdAndStatusInAndIsActiveTrueAndSlotStartBetween(facilityId,status,start, end);

    }

    private void checkPermissions(CurrentActor actor) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), Permissions.DOCTOR_UNAVAILABILITY_EDIT);
        }
    }

  /*  public List<ApptListItem> getConfirmedAppointments(CurrentActor actor,
            Long doctorId,
            LocalDateTime start,
            LocalDateTime end) {
        checkPermissions(actor);

        List<ApptListItemProj> apptListRes = new ArrayList<>();
        List<ApptEntity> apptEntityList  = apptRepo.findConfirmedAppointmentsBetween(doctorId, start, end);

        apptListRes = convertToProj(apptEntityList);

        LocalDateTime now = LocalDateTime.now();

        List<ApptListItem> items = apptListRes.stream()
                .map(proj -> mapToApptListItem(proj, now))
                .toList();

        return items;
    }

    public List<ApptListItemProj> convertToProj(List<ApptEntity> entities) {

        return entities.stream()
                .map(a -> {
                    ApptListItemProj proj = new ApptListItemProj();

                    proj.setApptId(a.getApptId());
                    proj.setStatus(a.getStatus());
                    proj.setPatientId(a.getPatientId());
                    proj.setDoctorId(a.getDoctorId());
                    proj.setSlotStartsAt(a.getStartsAt());
                    proj.setSlotEndsAt(a.getEndsAt());
                    proj.setHoldExpiresAt(a.getHoldExpiresAt());
                    proj.setIsExpired(a.getIsExpired());
                    proj.setExpiredAt(a.getExpiredAt());
                    proj.setCreatedAt(a.getCreatedAt());

                    proj.setHasMedicalRecordsToUpload(a.getHasMedicalRecordsToUpload());
                    proj.setIsMedicalRecordsUploaded(a.getIsMedicalRecordsUploaded());

                    proj.setIsFreeAppointment(a.getIsFreeAppointment());

                    return proj;
                })
                .toList();
    }



    private ApptListItem mapToApptListItem(ApptListItemProj proj, LocalDateTime now) {
        ApptListItem dto = new ApptListItem();

        // Basic Appointment Info
        dto.setApptId(proj.getApptId());
        dto.setStatus(proj.getStatus());
        dto.setHoldExpiresAt(proj.getHoldExpiresAt());

       *//* // Compute Derived Status
        ApptDerivedStatus derivedStatus = apptStatusResolver.resolveApptStatus(
                proj.getStatus(),
                proj.getHoldExpiresAt(),
                proj.getIsExpired()
        );*//*
//        dto.setDerivedStatus(derivedStatus);
        dto.setIsExpired(proj.getIsExpired());
        dto.setExpiredAt(proj.getExpiredAt());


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

      *//*  // Compute Derived Payment Status
        ApptDerivedPaymentStatus derivedPaymentStatus = apptStatusResolver.resolveApptPaymentStatus(
                proj.getHoldExpiresAt(),
                now,
                Boolean.TRUE.equals(proj.getIsFreeAppointment()),
                proj.getPaymentStatus(),
                proj.getRefundedAmount()
        );
        dto.setDerivedPaymentStatus(derivedPaymentStatus);*//*

        // Medical Records Info
        dto.setHasMedicalRecordsToUpload(proj.getHasMedicalRecordsToUpload());
        dto.setIsMedicalRecordsUploaded(proj.getIsMedicalRecordsUploaded());

        // Clinical Category Info
        dto.setClinicalCategoryId(proj.getClinicalCategoryId());
        dto.setClinicalCategoryName(proj.getClinicalCategoryName());

        // Appt Type Info
        dto.setApptTypeId(proj.getApptTypeId());
        dto.setApptTypeName(proj.getApptTypeName());

        // Audit Info
        dto.setCreatedAt(proj.getCreatedAt());

        return dto;
    }

    public QueryApptListRes queryApptList(
            @NotNull CurrentActor actor) {
        checkPermissions(actor);

        // Extract actor type info for repository layer
        boolean isActorPatient = actor.getType().isPatient();
        boolean isActorDoctor = actor.getType().isStaff() && actor.asStaff().getRoleType().isDoctor();

        PagedDbRes<ApptListItemProj> dbRes = bookedQueryApptRepo.queryApptList(
                isActorPatient,
                isActorDoctor,
                actor.getFacilityId()
        );

        LocalDateTime now = LocalDateTime.now();
        List<ApptListItem> items = dbRes.getContent().stream()
                .map(proj -> mapToApptListItem(proj, now))
                .toList();

        // Get status counts (uses same base filters, excluding derived status/payment status filters)
        QueryApptListRes.ApptDerivedStatusCount statusCounts = queryApptListRepo.getStatusCounts(
                isActorPatient,
                isActorDoctor,
                actor.getFacilityId(),
                req
        );

        return new QueryApptListRes(
                items,
                dbRes.getTotalElements(),
                req.getPageNumber(),
                req.getPageSize(),
                statusCounts
        );
    }*/
}

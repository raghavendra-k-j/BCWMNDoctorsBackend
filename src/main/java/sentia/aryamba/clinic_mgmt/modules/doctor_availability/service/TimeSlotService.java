package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptListRes;
import sentia.aryamba.clinic_mgmt.modules.appointments.projs.ApptListItemProj;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorTimeslotRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TimeSlotService {

    private final DoctorTimeslotRepository doctorTimeslotRepository;
    private final ApptRepo apptRepo;
    private final StaffAccessService staffAccessService;


    public boolean areSlotsBooked(CurrentActor actor,Long doctorId, LocalDateTime start, LocalDateTime end) {

        checkPermissions(actor);
        return doctorTimeslotRepository
                .existsByDoctorIdAndStatusAndIsActiveTrueAndSlotStartBetween(
                        doctorId,"Booked",
                        start,
                        end
                );
    }

    public List<ApptListItemProj> getConfirmedAppointments(CurrentActor actor,
            Long doctorId,
            LocalDateTime start,
            LocalDateTime end) {
        checkPermissions(actor);

        List<ApptListItemProj> apptListRes = new ArrayList<>();
        List<ApptEntity> apptEntityList  = apptRepo.findConfirmedAppointmentsBetween(doctorId, start, end);

        apptListRes = convertToProj(apptEntityList);
        return apptListRes;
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

    private void checkPermissions(CurrentActor actor) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), Permissions.DOCTOR_UNAVAILABILITY_EDIT);
        }
    }
}

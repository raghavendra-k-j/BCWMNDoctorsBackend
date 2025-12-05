package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository.DoctorNonWorkingDayRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.CurrentPregnancyEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.CurrentPregnancyRepo;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DocNonWorkingDaysDetailHelper {


    private final StaffAccessService staffAccessService;
    private final DoctorNonWorkingDayRepository currentPregnancyRepo;
    private final AppMessageSource ms;
    private final StaffActorService staffActorService;

    public DoctorNonworkingDaysDetails buildPatientDetailsFromEntity(DoctorNonWorkingDay entity) {
        if (entity == null) {
            return null;
        }
        DoctorNonworkingDaysDetails details = new DoctorNonworkingDaysDetails();

        // IDs
        details.setLeaveId(entity.getLeaveId());
        details.setLeaveDate(entity.getLeaveDate());
        details.setBranchId(entity.getBranchId());

        // Basic Info
        details.setDoctorId(entity.getDoctorId());
        details.setFromTime(entity.getFromDateTime());
        details.setToTime(entity.getToDateTime());
        details.setDescription(entity.getDescription());


       /* // Audit Info
        details.setCreatedAt(entity.getCreatedAt());
        details.setUpdatedAt(entity.getUpdatedAt());

        Long createdById = entity.getCreatedBy();
        Long updatedById = entity.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);
        var actors = staffActorService.findAllByIds(actorIds);

        details.setCreator(createdById != null ? actors.get(createdById) : null);
        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);*/

        return details;
    }



    private DoctorNonworkingDaysDetails mapToPregDetails(DoctorNonWorkingDay req) {
        DoctorNonworkingDaysDetails entity = new DoctorNonworkingDaysDetails();

        entity.setBranchId(req.getBranchId());
        entity.setLeaveDate(req.getLeaveDate());
        entity.setLeaveId(req.getLeaveId());
        entity.setDoctorId(req.getDoctorId());
        entity.setFromTime(req.getFromDateTime());
        entity.setToTime(req.getToDateTime());
        entity.setDescription(req.getDescription());


        /*entity.setCreatedAt(req.getCreatedAt());
        entity.setUpdatedAt(req.getUpdatedAt());*/

        Long createdById = req.getCreatedBy();
        Long updatedById = req.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);

        Map<Long, StaffActor> actors = actorIds.isEmpty()
                ? Map.of()
                : staffActorService.findAllByIds(actorIds);

//        entity.setCreator(createdById != null ? actors.get(createdById) : null);
//        entity.setUpdater(updatedById != null ? actors.get(updatedById) : null);
        return entity;
    }


    public List<DoctorNonworkingDaysDetails> buildScopedPregnancyDetails(Long branchId,Long patientId) {
        if (  patientId == null) {
            return null;
        }
        List<DoctorNonWorkingDay> currentPregOpt =
                currentPregnancyRepo.findByBranchIdAndDoctorId(branchId,patientId);
        return currentPregOpt.stream()
                .map(this::mapToPregDetails)
                .collect(Collectors.toList());

    }


//    private CurrentPregnancyDetails mapToPregDetails(CurrentPregnancyEntity req) {
//        CurrentPregnancyDetails entity = new CurrentPregnancyDetails();
//
//        entity.setCurPregId(req.getCurPregId());
//        entity.setBranchId(req.getBranchId());
//        entity.setPatientId(req.getPatientId());
//        entity.setPatientPregId(req.getPatientPregId());
//        entity.setLmpDate(req.getLmpDate());
//        entity.setEddDate(req.getEddDate());
//        entity.setScanEDD(req.getScanEDD());
//        entity.setEndDate(req.getEndDate());
//        entity.setOutCome(req.getOutCome());
//
//
//        entity.setCreatedAt(req.getCreatedAt());
//        entity.setUpdatedAt(req.getUpdatedAt());
//
//        Long createdById = req.getCreatedBy();
//        Long updatedById = req.getUpdatedBy();
//
//        Set<Long> actorIds = new HashSet<>(2);
//        if (createdById != null) actorIds.add(createdById);
//        if (updatedById != null) actorIds.add(updatedById);
//
//        Map<Long, StaffActor> actors = actorIds.isEmpty()
//                ? Map.of()
//                : staffActorService.findAllByIds(actorIds);
//
//        entity.setCreator(createdById != null ? actors.get(createdById) : null);
//        entity.setUpdater(updatedById != null ? actors.get(updatedById) : null);
//        return entity;
//    }


}

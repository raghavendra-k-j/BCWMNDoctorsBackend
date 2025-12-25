package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository.DoctorNonWorkingDayRepository;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DocNonWorkingDaysDetailHelper {


    private final StaffAccessService staffAccessService;
    private final DoctorNonWorkingDayRepository doctorNonWorkingDayRepository;
    private final AppMessageSource ms;
    private final StaffActorService staffActorService;

    public DoctorNonworkingDaysDetails buildNonWorkingDetailsFromEntity(DoctorNonWorkingDay entity) {
        if (entity == null) {
            return null;
        }
        DoctorNonworkingDaysDetails details = new DoctorNonworkingDaysDetails();

        // IDs
        details.setLeaveId(entity.getLeaveId());
        details.setLeaveDate(entity.getLeaveDate());
        details.setBranchId(entity.getBranchId());
        details.setBatchId(entity.getBatchId());

        // Basic Info
        details.setDoctorId(entity.getDoctorId());
        details.setFromTime(entity.getFromDateTime());
        details.setToTime(entity.getToDateTime());
        details.setDescription(entity.getDescription());
        details.setReason(entity.getReason());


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



/*
    private DoctorNonworkingDaysDetails mapToNonWorkingDetails(DoctorNonWorkingDay req) {
        DoctorNonworkingDaysDetails entity = new DoctorNonworkingDaysDetails();

        entity.setBranchId(req.getBranchId());
        entity.setLeaveDate(req.getLeaveDate());
        entity.setLeaveId(req.getLeaveId());
        entity.setDoctorId(req.getDoctorId());
        entity.setFromTime(req.getFromDateTime());
        entity.setToTime(req.getToDateTime());
        entity.setDescription(req.getDescription());

        entity.setFromDate(req.getFromDate());
        entity.setToDate(req.getToDate());

        if(entity.getFromDate() == null && entity.getToTime() == null)
        entity.setFullDay(true);
        else
            entity.setFullDay(false);


        */
/*entity.setCreatedAt(req.getCreatedAt());
        entity.setUpdatedAt(req.getUpdatedAt());*//*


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
*/


    public List<DoctorNonworkingDaysDetails> buildScopedNonWorkingDaysDetails(Long branchId, Long doctorId) {
        if (  doctorId == null) {
            return null;
        }
        List<DoctorNonWorkingDay> currentNonWorkingOpt =
                doctorNonWorkingDayRepository.findByBranchIdAndDoctorIdAndIsActiveTrue(branchId,doctorId);

        return mergeLeaveDays(currentNonWorkingOpt);
       /* return currentNonWorkingOpt.stream()
                .map(this::mapToNonWorkingDetails)
                .collect(Collectors.toList());*/

    }

    public List<DoctorNonworkingDaysDetails> mergeLeaveDays(List<DoctorNonWorkingDay> days) {

        if (days.isEmpty()) return Collections.emptyList();

        // 1. Group rows by transaction ID / batch ID
        /*Map<Long, List<DoctorNonWorkingDay>> grouped =
                days.stream().collect(Collectors.groupingBy(DoctorNonWorkingDay::getBatchId));
*/
        Map<Long, List<DoctorNonWorkingDay>> grouped =
                days.stream().collect(Collectors.groupingBy(DoctorNonWorkingDay::getBatchId));


        List<DoctorNonworkingDaysDetails> results = new ArrayList<>();

        // 2. Process each transaction separately
        for (Map.Entry<Long, List<DoctorNonWorkingDay>> entry : grouped.entrySet()) {

            List<DoctorNonWorkingDay> group = entry.getValue();

            // Sort by date
            group.sort(Comparator.comparing(DoctorNonWorkingDay::getLeaveDate));

            LocalDate start = group.get(0).getLeaveDate();
            LocalDate end   = group.get(0).getLeaveDate();

            for (int i = 1; i < group.size(); i++) {
                LocalDate curr = group.get(i).getLeaveDate();

                if (curr.equals(end.plusDays(1))) {
                    end = curr;
                }
            }


            DoctorNonworkingDaysDetails range = new DoctorNonworkingDaysDetails();
            range.setFromDate(start);
            range.setToDate(end);
            range.setDoctorId(group.get(0).getDoctorId());
            range.setFullDay(group.get(0).getFullDay());
            range.setDoctorId(group.get(0).getDoctorId());
            range.setFromTime(group.get(0).getFromDateTime());
            range.setToTime(group.get(0).getToDateTime());
            range.setDescription(group.get(0).getDescription());
            range.setReason(group.get(0).getReason());
            range.setLeaveId(group.get(0).getLeaveId());
            range.setBranchId(group.get(0).getBranchId());
            range.setBatchId(group.get(0).getBatchId());

            if(range.getFromTime() == null && range.getToTime() == null)
                range.setFullDay(true);
            else
                range.setFullDay(false);

            results.add(range);
        }

        // 3. Sort output by creation order (optional)
        results.sort(Comparator.comparing(DoctorNonworkingDaysDetails::getFromDate));

        return results;
    }

    public DoctorNonworkingDaysDetails buildDoctorNonWorkingDaysFromId(Long doctorId, Long batchId, Long leaveId) {
        if (doctorId  == null || batchId == null) {
            return null;
        }
        Optional<DoctorNonWorkingDay> doctorNonWorkingDaysOpt = doctorNonWorkingDayRepository.findByDoctorIdAndBatchIdAndLeaveId(doctorId,batchId,leaveId);
        return buildNonWorkingDetailsFromEntity(doctorNonWorkingDaysOpt.orElse(null));
    }

    /*public List<DoctorNonworkingDaysDetails> buildDoctorNonWorkingDaysFromId(Long doctorId, Long batchId) {
        if (doctorId  == null || batchId == null) {
            return null;
        }
        Optional<List<DoctorNonWorkingDay>> patientOpt = doctorNonWorkingDayRepository.findByDoctorIdAndBatchId(doctorId,batchId);
        return buildNonWorkingDetailsFromEntityList(patientOpt.orElse(null));
    }*/

/*
    public List<DoctorNonworkingDaysDetails> buildNonWorkingDetailsFromEntityList(List<DoctorNonWorkingDay> entityList) {
        List<DoctorNonworkingDaysDetails> nonworkingDaysDetailsList = new ArrayList<>();
        if (entityList == null) {
            return null;
        }
        for(DoctorNonWorkingDay entity : entityList)
        {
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


       */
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
        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);*//*


            nonworkingDaysDetailsList.add(details);

            }

        return nonworkingDaysDetailsList;
    }
*/



    /*public List<DoctorNonworkingDaysDetails> buildPatientDetailsFromIdold(Long doctorId, Long batchId) {
        if (doctorId == null || batchId == null) {
            return Collections.emptyList();
        }

        Optional<List<DoctorNonWorkingDay>> daysOpt =
                doctorNonWorkingDayRepository.findByDoctorIdAndBatchId(doctorId, batchId);

        List<DoctorNonWorkingDay> days = daysOpt.orElse(Collections.emptyList());

        return mergeLeaveDays(days);
    }
*/


    public List<DoctorNonworkingDaysDetails> buildScopedNonWorkingDaysDetailsById(Long branchId, Long doctorId,Long batchId) {
        if (  doctorId == null) {
            return null;
        }
        List<DoctorNonWorkingDay> currentNonWorkingOpt =
                doctorNonWorkingDayRepository.findByBranchIdAndDoctorIdAndBatchIdAndIsActiveTrue(branchId,doctorId,batchId);

        return mergeLeaveDays(currentNonWorkingOpt);
       /* return currentNonWorkingOpt.stream()
                .map(this::mapToNonWorkingDetails)
                .collect(Collectors.toList());*/

    }

}

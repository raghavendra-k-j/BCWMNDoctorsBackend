package sentia.aryamba.clinic_mgmt.modules.facility_holiday.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository.FacilityHolidayRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FacilityHolidayDetailHelper {

    private final FacilityHolidayRepository facilityHolidayRepository;

    public FacilityHolidayDetails buildFacilityHolidayEntity(FacilityHoliday entity) {
        if (entity == null) {
            return null;
        }
        FacilityHolidayDetails details = new FacilityHolidayDetails();

        // IDs
        details.setHolidayId(details.getHolidayId());
        details.setFacilityId(entity.getFacilityId());
        details.setBranchId(entity.getBranchId());

        // Basic Info
        details.setHolidayId(entity.getHolidayId());
        details.setDescription(entity.getDescription());
        details.setRecurrenceType(entity.getRecurrenceType());
        details.setHolidayId(entity.getHolidayId());
        details.setHolidayDate(entity.getHolidayDate());
        details.setFromDate(entity.getFromDate());
        details.setToDate(entity.getToDate());
        details.setFromTime(entity.getFromTime());
        details.setToTime(entity.getToTime());
        details.setReason(entity.getReason());
        details.setTransId(entity.getTransId());

        if(details.getFromTime() == null && details.getToTime() == null)
            details.setFullDay(true);
        else
            details.setFullDay(false);

        return details;
    }

    public FacilityHolidayDetails buildFacilityHolidayDetailsFromId(Long holidayId) {
        if (holidayId == null) {
            return null;
        }
        Optional<FacilityHoliday> facilityHolidayOpt = facilityHolidayRepository.findById(holidayId);
        return buildFacilityHolidayEntity(facilityHolidayOpt.orElse(null));
    }


    public List<FacilityHolidayDetails> buildScopedFacilityHolidayDetails(Long facilityId) {
        if (  facilityId == null) {
            return null;
        }
        List<FacilityHoliday> currentFacilityHolidayOpt =
                facilityHolidayRepository.findByFacilityIdAndIsActiveTrue(facilityId);

        return mergeLeaveDays(currentFacilityHolidayOpt);
       /* return currentNonWorkingOpt.stream()
                .map(this::mapToNonWorkingDetails)
                .collect(Collectors.toList());*/

    }

    public List<FacilityHolidayDetails> mergeLeaveDays(List<FacilityHoliday> days) {

        if (days.isEmpty()) return Collections.emptyList();

        // 1. Group rows by transaction ID / batch ID
        /*Map<Long, List<DoctorNonWorkingDay>> grouped =
                days.stream().collect(Collectors.groupingBy(DoctorNonWorkingDay::getBatchId));
*/
        Map<Long, List<FacilityHoliday>> grouped =
                days.stream().collect(Collectors.groupingBy(FacilityHoliday::getTransId));


        List<FacilityHolidayDetails> results = new ArrayList<>();

        // 2. Process each transaction separately
        for (Map.Entry<Long, List<FacilityHoliday>> entry : grouped.entrySet()) {

            List<FacilityHoliday> group = entry.getValue();

            // Sort by date
            group.sort(Comparator.comparing(FacilityHoliday::getHolidayDate));

            LocalDate start = group.get(0).getHolidayDate();
            LocalDate end   = group.get(0).getHolidayDate();

            for (int i = 1; i < group.size(); i++) {
                LocalDate curr = group.get(i).getHolidayDate();

                if (curr.equals(end.plusDays(1))) {
                    end = curr;
                }
            }


            FacilityHolidayDetails range = new FacilityHolidayDetails();
            range.setFromDate(start);
            range.setToDate(end);
            range.setFacilityId(group.get(0).getFacilityId());
            range.setBranchId(group.get(0).getBranchId());
            range.setHolidayId(group.get(0).getHolidayId());
            range.setHolidayDate(group.get(0).getHolidayDate());
            range.setDescription(group.get(0).getDescription());
            range.setFromTime(group.get(0).getFromTime());
            range.setToTime(group.get(0).getToTime());
//            range.setFromDate(group.get(0).getFromDate());
//            range.setToDate(group.get(0).getToDate());
            range.setDescription(group.get(0).getDescription());
            range.setReason(group.get(0).getReason());
            range.setTransId(group.get(0).getTransId());

            if(range.getFromTime() == null && range.getToTime() == null)
                range.setFullDay(true);
            else
                range.setFullDay(false);

            results.add(range);
        }

        // 3. Sort output by creation order (optional)
        results.sort(Comparator.comparing(FacilityHolidayDetails::getFromDate));

        return results;
    }

    public List<FacilityHolidayDetails> buildScopedFacilityHolidayDetailsById(Long facilityId, Integer transId) {
        if (  facilityId == null) {
            return null;
        }
        List<FacilityHoliday> currentFacilityHolidayOpt =
                facilityHolidayRepository.findByFacilityIdAndTransIdAndIsActiveTrue(facilityId,transId);

        return mergeLeaveDays(currentFacilityHolidayOpt);
       /* return currentNonWorkingOpt.stream()
                .map(this::mapToNonWorkingDetails)
                .collect(Collectors.toList());*/

    }

}

package sentia.aryamba.clinic_mgmt.modules.facility_holiday.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorAvailabilityRepository;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository.FacilityHolidayRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FacilityHolidayDetailHelper {

    private final FacilityHolidayRepository patientRepo;

    public FacilityHolidayDetails buildPatientDetailsFromEntity(FacilityHoliday entity) {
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
        details.setFromDate(entity.getFromDate());
        details.setToDate(entity.getToDate());
        details.setToTime(entity.getToTime());
        details.setReason(entity.getReason());

        return details;
    }

    public FacilityHolidayDetails buildPatientDetailsFromId(Long holidayId) {
        if (holidayId == null) {
            return null;
        }
        Optional<FacilityHoliday> patientOpt = patientRepo.findById(holidayId);
        return buildPatientDetailsFromEntity(patientOpt.orElse(null));
    }


    public List<FacilityHolidayDetails> buildScopedNonWorkingDaysDetails(Long facilityId) {
        if (  facilityId == null) {
            return null;
        }
        List<FacilityHoliday> currentNonWorkingOpt =
                patientRepo.findByFacilityIdAndIsActiveTrue(facilityId);

        return mergeLeaveDays(currentNonWorkingOpt);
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

            if(range.getFromDate() == null && range.getToTime() == null)
                range.setFullDay(true);
            else
                range.setFullDay(false);

            results.add(range);
        }

        // 3. Sort output by creation order (optional)
        results.sort(Comparator.comparing(FacilityHolidayDetails::getFromDate));

        return results;
    }


}

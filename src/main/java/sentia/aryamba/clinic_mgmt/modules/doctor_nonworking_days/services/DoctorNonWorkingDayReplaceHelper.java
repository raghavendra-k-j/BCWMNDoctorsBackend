package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository.DoctorNonWorkingDayRepository;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository.FacilityHolidayRepository;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.services.FacilityHolidayHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;



@Service
@RequiredArgsConstructor
public class DoctorNonWorkingDayReplaceHelper {

    private final DoctorNonWorkingDaysHelperService doctorNonWorkingDaysHelperService;
    private final DoctorNonWorkingDayRepository doctorNonWorkingDayRepository;

    @Transactional
    public void replaceDateRange(
            CurrentStaff actor,
            Long facilityId,
            Long transId,
            List<LocalDate> newDates
    ) {
        // Fetch existing active holidays for this batch
        List<DoctorNonWorkingDay> existingHolidays =
                doctorNonWorkingDayRepository.findByBranchIdAndDoctorIdAndIsActiveTrue(
                        facilityId, transId);

        Set<LocalDate> newDateSet = new HashSet<>(newDates);

        // Deactivate dates that no longer exist
        for (DoctorNonWorkingDay old : existingHolidays) {
            if (!newDateSet.contains(old.getLeaveDate())) {
                old.setIsActive(false);
                old.setUpdatedBy(actor.getId());
                old.setUpdatedAt(LocalDateTime.now());
                doctorNonWorkingDayRepository.save(old);
            }
        }
    }
}


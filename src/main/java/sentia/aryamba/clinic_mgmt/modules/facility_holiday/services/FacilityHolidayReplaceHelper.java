package sentia.aryamba.clinic_mgmt.modules.facility_holiday.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository.FacilityHolidayRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FacilityHolidayReplaceHelper {

    private final FacilityHolidayHelperService facilityHolidayHelperService;
    private final FacilityHolidayRepository facilityHolidayRepo;

    @Transactional
    public void replaceDateRange(
            CurrentStaff actor,
            Long facilityId,
            Long transId,
            List<LocalDate> newDates
    ) {
        // Fetch existing active holidays for this batch
        List<FacilityHoliday> existingHolidays =
                facilityHolidayRepo.findByFacilityIdAndTransIdAndIsActiveTrue(
                         facilityId, transId);

        Set<LocalDate> newDateSet = new HashSet<>(newDates);

        // Deactivate dates that no longer exist
        for (FacilityHoliday old : existingHolidays) {
            if (!newDateSet.contains(old.getHolidayDate())) {
                old.setIsActive(false);
                old.setUpdatedBy(actor.getId());
                old.setUpdatedAt(LocalDateTime.now());
                facilityHolidayRepo.save(old);
            }
        }
    }
}


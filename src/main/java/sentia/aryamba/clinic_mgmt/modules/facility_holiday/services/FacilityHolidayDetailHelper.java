package sentia.aryamba.clinic_mgmt.modules.facility_holiday.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorAvailabilityRepository;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository.FacilityHolidayRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FacilityHolidayDetailHelper {

    private final FacilityHolidayRepository patientRepo;
    private final StaffActorService staffActorService;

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

        return details;
    }

    public FacilityHolidayDetails buildPatientDetailsFromId(Long holidayId) {
        if (holidayId == null) {
            return null;
        }
        Optional<FacilityHoliday> patientOpt = patientRepo.findById(holidayId);
        return buildPatientDetailsFromEntity(patientOpt.orElse(null));
    }
}

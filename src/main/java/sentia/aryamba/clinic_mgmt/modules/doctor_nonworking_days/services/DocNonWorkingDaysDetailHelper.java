package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DocNonWorkingDaysDetailHelper {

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
}

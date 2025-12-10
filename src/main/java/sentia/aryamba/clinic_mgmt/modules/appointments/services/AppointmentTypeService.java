package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.AppointmentType;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.AppointmentTypeRepo;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.AppointmentTypeMasterEntity;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentTypeService {

    private final AppointmentTypeRepo appointmentTypeRepo;

    public List<AppointmentType> getAppointmentTypes() {
        List<AppointmentTypeMasterEntity> entities = appointmentTypeRepo.findAll();
        return entities.stream()
                .map(this::toModel)
                .toList();
    }

    private AppointmentType toModel(AppointmentTypeMasterEntity entity) {
        return AppointmentType.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .build();
    }
}

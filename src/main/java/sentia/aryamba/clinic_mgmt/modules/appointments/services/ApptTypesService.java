package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptType;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptTypeRepo;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.AppointmentTypeMasterEntity;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApptTypesService {

    private final ApptTypeRepo apptTypeRepo;

    public List<ApptType> getApptTypes() {
        List<AppointmentTypeMasterEntity> entities = apptTypeRepo.findAll();
        return entities.stream().map(this::toApptModel).toList();
    }

    private ApptType toApptModel(AppointmentTypeMasterEntity entity) {
        return new ApptType(entity.getId(), entity.getName());
    }
}

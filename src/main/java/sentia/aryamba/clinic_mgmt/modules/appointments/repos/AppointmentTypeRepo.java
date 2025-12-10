package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.AppointmentTypeMasterEntity;

@Repository
public interface AppointmentTypeRepo extends JpaRepository<AppointmentTypeMasterEntity, Integer> {
}

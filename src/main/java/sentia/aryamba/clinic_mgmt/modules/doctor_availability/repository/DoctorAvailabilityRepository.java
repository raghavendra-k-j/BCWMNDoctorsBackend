package sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;

import java.util.List;

@Repository
public interface DoctorAvailabilityRepository extends
        JpaRepository<DoctorAvailability, Long>,
        JpaSpecificationExecutor<DoctorAvailability> {
    List<DoctorAvailability> findByDoctorId(Long patientId);
    // JpaSpecificationExecutor allows dynamic filtering (used in search method)
}
package sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;

@Repository
public interface DoctorAvailabilityRepository extends
        JpaRepository<DoctorAvailability, Integer>,
        JpaSpecificationExecutor<DoctorAvailability> {
    // JpaSpecificationExecutor allows dynamic filtering (used in search method)
}
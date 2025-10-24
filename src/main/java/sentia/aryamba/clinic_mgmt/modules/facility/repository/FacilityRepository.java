package sentia.aryamba.clinic_mgmt.modules.facility.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;

import java.util.Optional;

@Repository
public interface FacilityRepository extends JpaRepository<Facility, String>, JpaSpecificationExecutor<Facility> {
    Optional<Facility> findByFacilityName(String facilityName);
    Optional<Facility> findByEmail(String email);
    Optional<Facility> findByContactNumber(String contactNumber);
    boolean existsByEmail(String email);
    boolean existsByContactNumber(String contactNumber);
}

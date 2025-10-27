package sentia.aryamba.clinic_mgmt.modules.facilityStaff.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.entity.DoctorDetails;

@Repository
public interface DoctorDetailsRepo extends JpaRepository<DoctorDetails,Long> {

    DoctorDetails findByDoctorId(String userId);
}

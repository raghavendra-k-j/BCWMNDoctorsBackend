package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;

import javax.swing.text.html.Option;
import java.util.Optional;

@Repository
public interface DoctorRepo extends JpaRepository<DoctorEntity, Long> {
    Optional<DoctorEntity> findByStaffId(Long staffId);
    Optional<DoctorEntity> findByStaffIdAndFacilityId(Long doctorId, Long facilityId);
}

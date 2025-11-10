package sentia.aryamba.clinic_mgmt.modules.patientanc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sentia.aryamba.clinic_mgmt.modules.patientanc.entity.ANC;

public interface ANCRepository extends JpaRepository<ANC,Integer> {
}

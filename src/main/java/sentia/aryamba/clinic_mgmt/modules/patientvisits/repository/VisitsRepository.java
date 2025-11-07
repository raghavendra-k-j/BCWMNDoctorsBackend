package sentia.aryamba.clinic_mgmt.modules.patientvisits.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientvisits.entity.Visits;

import java.util.List;

@Repository
public interface VisitsRepository extends JpaRepository<Visits,Long> {
    List<Visits> findByvisWomanId(String visWomanId);
}

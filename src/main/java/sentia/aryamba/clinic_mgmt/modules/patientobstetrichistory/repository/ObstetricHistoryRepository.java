package sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.entity.ObstetricHistory;

import java.util.List;

@Repository
public interface ObstetricHistoryRepository extends JpaRepository<ObstetricHistory, Long> {
    List<ObstetricHistory> findByObsWomanid(String obsWomanid);
}

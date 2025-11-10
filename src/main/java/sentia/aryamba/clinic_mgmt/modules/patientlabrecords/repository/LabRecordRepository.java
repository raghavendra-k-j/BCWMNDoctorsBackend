package sentia.aryamba.clinic_mgmt.modules.patientlabrecords.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientlabrecords.entity.LabRecords;

import java.util.List;

@Repository
public interface LabRecordRepository extends JpaRepository<LabRecords,Integer> {
    List<LabRecords> findLabRecordsByVisWomanId(String visWomanId);
}

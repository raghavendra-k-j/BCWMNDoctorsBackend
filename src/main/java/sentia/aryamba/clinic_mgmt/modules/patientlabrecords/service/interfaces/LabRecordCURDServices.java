package sentia.aryamba.clinic_mgmt.modules.patientlabrecords.service.interfaces;

import sentia.aryamba.clinic_mgmt.modules.patientlabrecords.entity.LabRecords;

import java.util.List;

public interface LabRecordCURDServices {
    LabRecords createLabRecord(LabRecords patient);

    List<LabRecords> findLabRecordByWomanId(String visWomanId);
}

package sentia.aryamba.clinic_mgmt.modules.patientlabrecords.service;

import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientlabrecords.entity.LabRecords;
import sentia.aryamba.clinic_mgmt.modules.patientlabrecords.repository.LabRecordRepository;
import sentia.aryamba.clinic_mgmt.modules.patientlabrecords.service.interfaces.LabRecordCURDServices;

import java.util.List;

@Service
public class LabRecordServiceImpl implements LabRecordCURDServices {

    LabRecordRepository labRecordRepository;
    @Override
    public LabRecords createLabRecord(LabRecords labrecord) {
        return labRecordRepository.save(labrecord);
    }

    @Override
    public List<LabRecords> findLabRecordByWomanId(String visWomanId) {
        return labRecordRepository.findLabRecordsByVisWomanId(visWomanId);
    }
}

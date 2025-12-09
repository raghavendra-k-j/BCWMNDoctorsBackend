package sentia.aryamba.clinic_mgmt.modules.patientreports.services;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.repository.PatientUploadedReportRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class PatientUploadedReportService {

    private final PatientUploadedReportRepository patientUploadedReport;

    public List<PatientUploadedReport> getPatientReportByAppointmentId(Long appointmentId) {

        return patientUploadedReport.findByAppointmentId(appointmentId);


    }
}

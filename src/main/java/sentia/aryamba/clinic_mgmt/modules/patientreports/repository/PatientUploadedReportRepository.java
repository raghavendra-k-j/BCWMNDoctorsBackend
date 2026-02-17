package sentia.aryamba.clinic_mgmt.modules.patientreports.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;

import java.util.List;

@Repository
public interface PatientUploadedReportRepository  extends
        JpaRepository<PatientUploadedReport, Long>,
        JpaSpecificationExecutor<PatientUploadedReport> {

    List<PatientUploadedReport> findByAppointmentIdAndIsActiveTrueOrderByCreatedAtAsc(Long appointmentId);

    List<PatientUploadedReport> findByPatientIdAndIsActiveTrue(String patientId);

    PatientUploadedReport findByPatientIdAndPatientUploadedReportId(String patientId, Integer availabilityId);

    long countByAppointmentIdAndIsActiveTrue(Long appointmentId);

//    List<PatientUploadedReport> findByPatientUploadedReportId(int i);
}

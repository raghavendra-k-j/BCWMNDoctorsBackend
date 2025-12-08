package sentia.aryamba.clinic_mgmt.modules.patientreports.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;

@Repository
public interface PatientUploadedReportRepository  extends
        JpaRepository<PatientUploadedReport, Long>,
        JpaSpecificationExecutor<PatientUploadedReport> {
}

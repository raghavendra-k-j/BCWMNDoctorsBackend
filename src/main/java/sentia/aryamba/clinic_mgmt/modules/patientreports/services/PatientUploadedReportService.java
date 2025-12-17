package sentia.aryamba.clinic_mgmt.modules.patientreports.services;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.config.StorageProperties;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDTO;
import sentia.aryamba.clinic_mgmt.modules.patientreports.repository.PatientUploadedReportRepository;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@AllArgsConstructor
public class PatientUploadedReportService {

    private final PatientUploadedReportRepository patientUploadedReport;
    @Autowired
    private StorageProperties storageProperties;
    private final PatientRepo patientRepo;

    public List<PatientUploadedReportDTO> getPatientReportByAppointmentId(Long appointmentId) {

//        return patientUploadedReport.findByAppointmentId(appointmentId);

        List<PatientUploadedReport> reports = patientUploadedReport.findByAppointmentId(appointmentId);

        return reports.stream().map(r -> {
            PatientUploadedReportDTO dto = new PatientUploadedReportDTO();

            dto.setId(r.getPatientUploadedReportId());
            dto.setFileName(r.getReportName());
//            dto.setFileType(r.getFileType());
            dto.setUploadDate(r.getCreatedAt().toString());

            // Build file download URL
            dto.setFileUrl("/api/reports/files/" + r.getReportUrl());
            dto.setFacilityName(r.getReportDoneFacilityName());
            dto.setDescription(r.getDescription());
            return dto;
        }).toList();


    }

    public Map<String, String> uploadFile(MultipartFile file,Long patientid) throws IOException {

        // Base upload directory on server
//        String uploadDir = "C:\\Sentiacare";  // CHANGE as needed

        // Ensure folder exists
        File directory = new File(storageProperties.getUploadPath());
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Generate unique filename
        String originalName = file.getOriginalFilename();
        String extension = "";

        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf("."));
        }

//        String generatedFileName = UUID.randomUUID().toString() + extension;


        String hospitalNo = patientRepo.findHospitalNoByPatientId(patientid);

        if(hospitalNo == null || hospitalNo.isBlank())
            hospitalNo  = patientid.toString();

        String generatedFileName = hospitalNo + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));


        // Full path
        Path destination = Paths.get(storageProperties.getUploadPath() +"\\"+ generatedFileName);

        // Save file to server
        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

        // Return file info
        Map<String, String> response = new HashMap<>();
        response.put("fileName", generatedFileName);
        response.put("filePath", destination.toString());
        response.put("url", "/api/reports/download/" + generatedFileName);
        return response;
    }

    public List<PatientUploadedReportDTO> getPatientReportByPatientId(Long patientId) {
        List<PatientUploadedReport> reports = patientUploadedReport.findByPatientIdAndIsActiveTrue(patientId);
        return reports.stream().map(r -> {
            PatientUploadedReportDTO dto = new PatientUploadedReportDTO();
            dto.setId(r.getPatientUploadedReportId());
            dto.setFileName(r.getReportName());
            dto.setUploadDate(r.getCreatedAt().toString());
            dto.setFileUrl("/api/reports/files/" + r.getReportUrl());
            dto.setFacilityName(r.getReportDoneFacilityName());
            dto.setDescription(r.getDescription());
            dto.setReportType(r.getReportType());
            dto.setReportDoneLocation(r.getReportDoneLocation());
            return dto;
        }).toList();
    }
}

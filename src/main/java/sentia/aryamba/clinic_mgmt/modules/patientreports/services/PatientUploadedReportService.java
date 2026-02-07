package sentia.aryamba.clinic_mgmt.modules.patientreports.services;

import jakarta.persistence.criteria.Predicate;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import sentia.aryamba.clinic_mgmt.config.StorageProperties;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.patientlabrecords.SignedUrlUtil;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDTO;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDetails;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportSearchFields;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.patientreports.repository.PatientUploadedReportRepository;
import sentia.aryamba.clinic_mgmt.modules.patientreports.specification.PatientUploadedReportSpecification;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.utils.PredicateBuilder;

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
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class PatientUploadedReportService {

    private final PatientUploadedReportRepository patientUploadedReport;
    @Autowired
    private StorageProperties storageProperties;
    private final PatientRepo patientRepo;
    @Autowired
    private SignedUrlService signedUrlService;
    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;
    private final PatientUploadedReportDetailService patientUploadedReportDetailService;



    public List<PatientUploadedReportDTO> getPatientReportByAppointmentId(Long appointmentId) {

//        return patientUploadedReport.findByAppointmentId(appointmentId);

        List<PatientUploadedReport> reports = patientUploadedReport.findByAppointmentIdAndIsActiveTrueOrderByAppointmentIdAsc(appointmentId);

        return reports.stream().map(r -> {
            PatientUploadedReportDTO dto = new PatientUploadedReportDTO();

            dto.setId(r.getPatientUploadedReportId());

            dto.setFileName(r.getReportName());
//            dto.setFileType(r.getFileType());
            dto.setUploadDate(r.getReportDoneAt());

            // Build file download URL
            dto.setFileUrl("/api/reports/files/" + r.getReportUrl());
            dto.setFacilityName(r.getReportDoneFacilityName());
            dto.setDescription(r.getDescription());
            dto.setReportOriginalName(r.getReportOriginalName());
            dto.setReportType(r.getReportType());
            dto.setReportDoneLocation(r.getReportDoneLocation());
            dto.setFacilityName(r.getReportDoneFacilityName());
            dto.setCreatedDate(r.getCreatedAt());
            dto.setUpdatedDate(r.getUpdatedAt());
            return dto;
        }).toList();


    }

    public Map<String, String> uploadFile(MultipartFile file,String patientid, String reportType) throws IOException {

        // Base upload directory on server
//        String uploadDir = "C:\\Sentiacare";  // CHANGE as needed

        // Ensure folder exists
        String strDirectory  = storageProperties.getUploadPath()+"\\"+reportType;

        File directory = new File(strDirectory);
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


//        String hospitalNo = patientRepo.findHospitalNoByPatientId(patientid);
/*
        if(hospitalNo == null || hospitalNo.isBlank())
            hospitalNo  = patientid.toString();*/

        String generatedFileName = patientid.toString() + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"))+extension;


        // Full path
        Path destination = Paths.get(strDirectory +"\\"+ generatedFileName);

        // Save file to server
        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

        // 🔗 PUBLIC URL (STATIC RESOURCE)
        String fileUrl = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/files/"+reportType+"/")
                .path(generatedFileName)
                .toUriString();

//        String accessUrl = new  signedUrlService.generateUrl(generatedFileName);

        String accessUrl = signedUrlService.generateUrl(generatedFileName);



        String signedUrl = SignedUrlUtil.generate("/files/"+reportType+"/"+generatedFileName, 600);

        String relativePath = "/files/" + reportType + "/" + generatedFileName;
        String accessUrlNew = signedUrlService.generateUrl(relativePath);

        // Return file info
        Map<String, String> response = new HashMap<>();
        response.put("originalFileName",originalName);
        response.put("fileName", generatedFileName);
        response.put("filePath", destination.toString());
        response.put("url", "/patient-uploaded-report-controller/viewReport" + generatedFileName);
        response.put("urlForView", fileUrl);
        response.put("accessurl", accessUrl);
        response.put("signedurl",signedUrl);
        response.put("accessurlNew", accessUrlNew);
        return response;
    }

    public List<PatientUploadedReportDTO> getPatientReportByPatientId(String  patientId) {
        List<PatientUploadedReport> reports = patientUploadedReport.findByPatientIdAndIsActiveTrue(patientId);
        return reports.stream().map(r -> {
            PatientUploadedReportDTO dto = new PatientUploadedReportDTO();
            dto.setId(r.getPatientUploadedReportId());
            dto.setFileName(r.getReportName());
            dto.setUploadDate(r.getReportDoneAt());
            dto.setFileUrl("/api/reports/files/" + r.getReportUrl());
            dto.setFacilityName(r.getReportDoneFacilityName());
            dto.setDescription(r.getDescription());
            dto.setReportType(r.getReportType());
            dto.setReportDoneLocation(r.getReportDoneLocation());
            return dto;
        }).toList();
    }

    public Page<PatientUploadedReport> searchNotificationChannels(NotificationChannelSearchRequest request,String patientId) {


        if (request.getFilters() != null) {
            request.getFilters().remove("patient");
        }

        if (request.getSortFields() != null) {
            request.getSortFields().remove("patient");
        }

        // Sorting
        List<Sort.Order> sortOrders = request.getSortFields() != null && !request.getSortFields().isEmpty()
                ? request.getSortFields().entrySet().stream()
                .filter(e -> PatientUploadedReportSearchFields.ALLOWED_SORT_FIELDS.contains(e.getKey()))
                .map(e -> new Sort.Order(
                        e.getValue().equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC,
                        e.getKey()))
                .collect(Collectors.toList())
                : List.of(new Sort.Order(Sort.Direction.ASC, PatientUploadedReportSearchFields.DEFAULT_SORT_FIELD));

        // Pagination
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), Sort.by(sortOrders));

        Specification<PatientUploadedReport> spec = (root, query, cb) -> {
            List<Predicate> predicates = PredicateBuilder.buildPredicates(
                    root, cb,
                    request.getFilters(),
                    request.getOperators(),
                    PatientUploadedReportSearchFields.ALLOWED_SEARCH_FIELDS
            );
            // Add active = true
            predicates.add(cb.equal(root.get("isActive"), true));
            predicates.add(cb.equal(root.get("patientId"),patientId));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return patientUploadedReport.findAll(spec, pageable);
    }


    public Page<PatientUploadedReport> searchReports(
            String patientId,
            PatientUploadedReportSearchRequest request
    ) {

        Sort sort = Sort.by(
                request.getSortDirection().equalsIgnoreCase("ASC")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC,
                request.getSortBy()
        );

        Pageable pageable = PageRequest.of(
                request.getPage(),
                request.getSize(),
                sort
        );

        Specification<PatientUploadedReport> spec =
                PatientUploadedReportSpecification.build(patientId, request);

        return patientUploadedReport.findAll(spec, pageable);
    }


    public PatientUploadedReportDetails getPatientUplodedReportId(CurrentActor staff, String  patientId, Integer patientUploadedReportId) {
//        staffAccessService.ensureAuthorized(staff);
        if (patientId == null) {
            throw HttpException.badRequest(ms.get(MPatientUploadedReport.patient_id_required));
        }

        PatientUploadedReportDetails patientUploadedReportDetails = patientUploadedReportDetailService.buildScopedPatientUploadedDetailsById(
                patientId,patientUploadedReportId);

        if (patientUploadedReportDetails == null) {
            throw HttpException.notFound(
                    ms.get(MPatientUploadedReport.patient_uploaded_report_not_found_title),
                    ms.get(MPatientUploadedReport.patient_uploaded_report_not_found_details)
            );
        }

        return patientUploadedReportDetails;
    }

}

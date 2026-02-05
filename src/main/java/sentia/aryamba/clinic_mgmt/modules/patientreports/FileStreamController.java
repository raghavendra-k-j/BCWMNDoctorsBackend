/*
package sentia.aryamba.clinic_mgmt.modules.patientreports;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDTO;
import sentia.aryamba.clinic_mgmt.modules.patientreports.repository.PatientUploadedReportRepository;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/files")
public class FileStreamController {

    @Value("${storage.upload-path}")
    private String storageLocation;

    @Autowired
    private LinkSignerService signer;

    private PatientUploadedReportRepository patientUploadedReportRepository;

//    @GetMapping("/stream/{filename}", produces = {MediaType.APPLICATION_PDF_VALUE, MediaType.IMAGE_JPEG_VALUE})
    @GetMapping(value = "/stream/{filename}",
            produces = {MediaType.APPLICATION_PDF_VALUE, MediaType.IMAGE_JPEG_VALUE})
    @ApiResponse(responseCode = "200", description = "Returns the file")
    public ResponseEntity<Resource> streamFile(
            @PathVariable String filename,
            @RequestParam long expires,
            @RequestParam String signature) {

        // 1. Check if the link has expired
       */
/* if (System.currentTimeMillis() > expires) {
            return ResponseEntity.status(HttpStatus.GONE).build();
        }*//*


        // 2. Re-verify the signature to ensure it wasn't tampered with
       */
/* String expectedSignature = signer.generateSignedUrl(filename);
        if (!expectedSignature.equals(signature)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }*//*


        // 3. Stream the file directly
        try {
            Path path = Paths.get(storageLocation).resolveApptStatus(filename);
            Resource resource = new UrlResource(path.toUri());

            String contentType = "application/JPEG"; // Or dynamically via Files.probeContentType(path)


            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/my-reports")
    public List<PatientUploadedReportDTO> getReports() {
        List<PatientUploadedReport> reports = patientUploadedReportRepository.findByPatientUploadedReportId(26);

        return reports.stream().map(r -> new PatientUploadedReportDTO(
                r.getPatientUploadedReportId(),
                r.getReportOriginalName(),
                signer.generateSignedUrl(r.getReportName()) // Generate temp link
        )).collect(Collectors.toList());
    }
}*/

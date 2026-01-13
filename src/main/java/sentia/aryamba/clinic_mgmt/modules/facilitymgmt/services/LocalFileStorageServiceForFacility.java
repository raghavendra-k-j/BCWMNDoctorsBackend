package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class LocalFileStorageServiceForFacility implements FileStorageService {

    @Value("${storage.upload-path}")
    private String logoBasePath;

    @Override
    public String uploadFacilityLogo(Long facilityId, MultipartFile file) throws IOException {

        String extension = getExtension(file.getOriginalFilename());
        String fileName = "facility_" + facilityId + "_logo." + extension;

        Path dir = Paths.get(logoBasePath, facilityId.toString());
        Files.createDirectories(dir);

        Path filePath = dir.resolve(fileName);
        file.transferTo(filePath.toFile());

        // URL exposed via static resource or controller
        return "/files/facilities/" + facilityId + "/" + fileName;
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "png";
        }
        return filename.substring(filename.lastIndexOf('.') + 1);
    }
}

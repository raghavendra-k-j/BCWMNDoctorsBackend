package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;


public interface FileStorageService {

    String uploadFacilityLogo(Long facilityId, MultipartFile file) throws IOException;
}

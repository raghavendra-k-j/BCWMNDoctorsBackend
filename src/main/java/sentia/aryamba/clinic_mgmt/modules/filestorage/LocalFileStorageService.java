package sentia.aryamba.clinic_mgmt.modules.filestorage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.config.FileStorageConfig;
import sentia.aryamba.clinic_mgmt.core.utils.URLPathConverter;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;

import java.io.File;
import java.io.IOException;

@Service
@Slf4j
@RequiredArgsConstructor
public class LocalFileStorageService {

    private final FileStorageConfig fileStorageConfig;
    private final UIDService uidService;


    @SuppressWarnings("UnusedReturnValue")
    public boolean deleteFile(String relativeURL) {
        String absolutePath = URLPathConverter.getAbsolutePath(fileStorageConfig.getRootDirPath(), relativeURL);
        File file = new File(absolutePath);
        if (file.exists()) {
            return file.delete();
        }
        return false;
    }

    /**
     * Takes the uploaded file and
     */
    public SaveFileRes saveFile(MultipartFile file, String absoluteDir) throws IOException {
        // Create destination directory if it doesn't exist
        File destinationDir = new File(absoluteDir);
        if (!destinationDir.exists()) {
            boolean isCreated = destinationDir.mkdirs();
            if (!isCreated) {
                throw new IOException("Failed to create directories: " + destinationDir.getAbsolutePath());
            }
        }


        // Generate unique file name
        String fileName = FilenameUtils.getName(file.getOriginalFilename());
        String fileExtension = StringUtils.trimToNull(FilenameUtils.getExtension(fileName));
        String uniqueFileName = uidService.generateUID() + (fileExtension != null ? "." + fileExtension : "");

        // Save the file
        File destFile = new File(destinationDir, uniqueFileName);
        file.transferTo(destFile);

        // Prepare response
        String absolutePath = destFile.getAbsolutePath();
        String relativeURL = URLPathConverter.getRelativeURL(fileStorageConfig.getRootDirPath(), absolutePath);
        SaveFileRes saveFileRes = new SaveFileRes();
        saveFileRes.setAbsolutePath(absolutePath);
        saveFileRes.setRelativeURL(relativeURL);
        return saveFileRes;
    }

}
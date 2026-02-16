package sentia.aryamba.clinic_mgmt.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import sentia.aryamba.clinic_mgmt.core.utils.FilePathUtils;

import java.io.File;

@Getter
@Configuration
public class FileStorageConfig {


    @Value("${file-storage.root-dir-path:}")
    private String rootDirPath;

    /**
     * Used for Storing Dynamic Files, That are usually uploaded by the user
     * Example: User Profile Picture, User Documents, etc
     */
    @Value("${file-storage.data-dir-name:data}")
    private String dataDirName;

    private String dataDirPath;

    @Value("${file-storage.resources-dir-name:resources}")
    private String resourcesDirName;

    private String resourcesDirPath;


    /**
     * Used for Storing Static Files, That are usually served by the application and which will not change frequently
     * Example: Images, CSS, JS, Excel Templates, etc
     */
    @Value("${file-storage.static-dir-name:static}")
    private String staticDirName;
    private String staticDirPath;


    @Value("${file-storage.temp-dir-name:temp}")
    private String tempDirName;

    private String tempDirPath;


    @PostConstruct
    public void init() {
        rootDirPath = StringUtils.trimToNull(rootDirPath);
        if (rootDirPath == null) {
            rootDirPath = FilePathUtils.getUserDir();
        }
        staticDirPath = rootDirPath + File.separator + staticDirName;
        dataDirPath = rootDirPath + File.separator + dataDirName;
        tempDirPath = rootDirPath + File.separator + tempDirName;
        resourcesDirPath = rootDirPath + File.separator + resourcesDirName;
    }

    public String getRootDirPath(String path) {
        return rootDirPath + File.separator + path;
    }

    public String getStaticDirPath(String path) {
        return staticDirPath + File.separator + path;
    }

    public String getDataDirPath(String path) {
        return dataDirPath + File.separator + path;
    }

    public String getTempDirPath(String path) {
        return tempDirPath + File.separator + path;
    }

    public String getResourcesDirPath(String path) {
        return resourcesDirPath + File.separator + path;
    }
}
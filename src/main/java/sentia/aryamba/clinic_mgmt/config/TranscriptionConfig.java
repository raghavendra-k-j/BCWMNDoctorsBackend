package sentia.aryamba.clinic_mgmt.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.unit.DataSize;

import java.io.File;
import java.time.Duration;
import java.util.LinkedHashSet;

/**
 * Configuration for audio transcription settings.
 * Includes storage paths and file constraints.
 */
@Component
@Getter
@RequiredArgsConstructor
public class TranscriptionConfig {

    private final FileStorageConfig fileStorageConfig;

    //#region Storage Config

    /**
     * Directory path for storing transcription audio files.
     * Defaults to {dataDir}/transcriptions
     */
    @Value("${transcription.storage-dir:}")
    private String storageDir;

    //#endregion

    //#region File Constraints

    /**
     * Maximum allowed audio file size.
     * Default: 25MB
     */
    @Value("${transcription.max-file-size:25MB}")
    private DataSize maxFileSize;

    /**
     * Allowed audio file extensions.
     * Default: wav, mp3, aiff, aac, ogg, flac
     */
    @Value("#{'${transcription.allowed-extensions:wav,mp3,aiff,aac,ogg,flac}'.split(',')}")
    private LinkedHashSet<String> allowedExtensions;

    /**
     * Minimum audio duration.
     * Default: 1 second
     */
    @Value("${transcription.min-duration:PT1S}")
    private Duration minDuration;

    /**
     * Maximum audio duration.
     * Default: 15 minutes
     */
    @Value("${transcription.max-duration:PT15M}")
    private Duration maxDuration;

    //#endregion

    @PostConstruct
    public void init() {
        storageDir = StringUtils.trimToNull(storageDir);
        if (storageDir == null) {
            storageDir = fileStorageConfig.getDataDirPath() + File.separator + "transcriptions";
        }
    }

    /**
     * Returns the maximum file size in megabytes.
     */
    public long getMaxFileSizeMB() {
        return maxFileSize.toMegabytes();
    }

    /**
     * Returns the maximum file size in bytes.
     */
    public long getMaxFileSizeBytes() {
        return maxFileSize.toBytes();
    }

    /**
     * Returns the minimum duration in seconds.
     */
    public long getMinDurationSeconds() {
        return minDuration.toSeconds();
    }

    /**
     * Returns the maximum duration in seconds.
     */
    public long getMaxDurationSeconds() {
        return maxDuration.toSeconds();
    }
}

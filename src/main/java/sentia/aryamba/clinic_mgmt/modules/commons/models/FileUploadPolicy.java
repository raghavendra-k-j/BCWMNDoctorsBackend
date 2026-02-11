package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.LinkedHashSet;

/**
 * Common file upload policy used by various upload types (images, documents etc.)
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class FileUploadPolicy {
    private Long maxFileSize;
    private LinkedHashSet<String> supportedExtensions;
}

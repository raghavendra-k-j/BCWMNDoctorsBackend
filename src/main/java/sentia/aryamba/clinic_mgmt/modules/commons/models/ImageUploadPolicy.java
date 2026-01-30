package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.*;

import java.util.LinkedHashSet;

/**
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ImageUploadPolicy {
    private Long maxFileSize;
    private LinkedHashSet<String> supportedExtensions;
    private String aspectRatio;
}

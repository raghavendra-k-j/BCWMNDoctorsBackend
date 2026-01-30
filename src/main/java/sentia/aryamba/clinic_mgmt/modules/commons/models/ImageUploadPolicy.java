package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
    private String maxFileSize;
    private LinkedHashSet<String> supportedExtensions;
    private String aspectRatio;
}

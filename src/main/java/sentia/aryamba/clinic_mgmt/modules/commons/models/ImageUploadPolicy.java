package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * Code Review: COMPLETED
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ImageUploadPolicy extends FileUploadPolicy {
    private String aspectRatio;
}
